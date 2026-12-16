package com.bloodzone.service;

import com.bloodzone.dto.donneur.*;
import com.bloodzone.entity.*;
import com.bloodzone.entity.enums.*;
import com.bloodzone.exception.RegleMetierException;
import com.bloodzone.exception.RessourceNonTrouveeException;
import com.bloodzone.repository.*;
import com.bloodzone.service.EligibiliteService.Eligibilite;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DonneurService {

    private static final LocalTime PREMIER_CRENEAU = LocalTime.of(8, 0);
    private static final LocalTime DERNIER_CRENEAU = LocalTime.of(15, 30);
    private static final int JOURS_RESERVABLES = 60;
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ProfilDonneurRepository profilDonneurRepository;
    private final ProfilEtablissementRepository profilEtablissementRepository;
    private final DemandeUrgenteRepository demandeUrgenteRepository;
    private final RendezVousDonRepository rendezVousDonRepository;
    private final DonRepository donRepository;
    private final EligibiliteService eligibiliteService;
    private final SuiviDemandeService suiviDemandeService;
    private final NotificationService notificationService;
    private final Clock horloge;

    @Value("${app.rendez-vous.places-par-creneau}")
    private int placesParCreneau;

    private ProfilDonneur profilDe(Utilisateur utilisateur) {
        return profilDonneurRepository.findByUtilisateur(utilisateur)
                .orElseThrow(() -> new RessourceNonTrouveeException("Profil donneur introuvable"));
    }

    @Transactional(readOnly = true)
    public TableauDeBordDonneurResponse tableauDeBord(Utilisateur utilisateur) {
        ProfilDonneur profil = profilDe(utilisateur);
        List<Don> dons = donRepository.findByProfilDonneurOrderByDateDonDesc(profil);
        Eligibilite eligibilite = eligibiliteService.aujourdhui(profil);
        LocalDate aujourdhui = LocalDate.now(horloge);
        GroupeSanguin groupe = profil.getGroupeSanguin();

        RendezVousResponse prochain = rendezVousDonRepository.findByProfilDonneurOrderByDateRendezVousDesc(profil).stream()
                .filter(r -> SuiviDemandeService.A_VENIR.contains(r.getStatut()) && !r.getDateRendezVous().isBefore(aujourdhui))
                .min(Comparator.comparing(RendezVousDon::getDateRendezVous))
                .map(RendezVousMapper::versDto).orElse(null);

        return TableauDeBordDonneurResponse.builder()
                .totalDons(dons.size())
                .pochesValidees(dons.stream().filter(d -> d.getStatutValidation() == StatutValidationDon.VALIDE).count())
                .pochesEnAnalyse(dons.stream().filter(d -> d.getStatutValidation() == StatutValidationDon.EN_ANALYSE).count())
                .dateDernierDon(profil.getDateDernierDon())
                .eligibleMaintenant(eligibilite.eligible())
                .prochaineDateEligibilite(eligibilite.prochaineDate())
                .motifIneligibilite(eligibilite.motif())
                .demandesUrgentesActives(demandesUrgentes(utilisateur).size())
                .groupeSanguin(groupe != null ? groupe.getLibelle() : null)
                .groupeVerifie(profil.aGroupeVerifie())
                .receveursCompatibles(groupe != null ? groupe.receveursCompatibles().stream().map(GroupeSanguin::getLibelle).toList() : List.of())
                .prochainRendezVous(prochain)
                .build();
    }

    /** Demandes ouvertes que ce donneur peut aider : sa ville d'abord, puis par urgence et date limite. */
    @Transactional(readOnly = true)
    public List<DemandeUrgenteResponse> demandesUrgentes(Utilisateur utilisateur) {
        ProfilDonneur profil = profilDe(utilisateur);
        if (profil.getGroupeSanguin() == null) return List.of();

        List<DemandeUrgente> demandes = demandeUrgenteRepository.findByGroupeSanguinRechercheInAndStatutAndDateLimiteAfter(
                profil.getGroupeSanguin().receveursCompatibles(), StatutDemande.OUVERTE, LocalDateTime.now(horloge));
        return suiviDemandeService.versDto(demandes).stream()
                .filter(d -> d.getDonneursManquants() > 0)
                .sorted(Comparator
                        .comparing((DemandeUrgenteResponse d) -> !Villes.memeVille(d.getVilleEtablissement(), profil.getVille()))
                        .thenComparing(d -> NiveauUrgence.valueOf(d.getNiveauUrgence()), Comparator.reverseOrder())
                        .thenComparing(DemandeUrgenteResponse::getDateLimite))
                .toList();
    }

    public List<EtablissementResponse> etablissements(Utilisateur utilisateur) {
        String ville = profilDe(utilisateur).getVille();
        return profilEtablissementRepository.findByStatutValidation(StatutValidation.VALIDE).stream()
                .filter(e -> e.getUtilisateur().peutSeConnecter())
                .sorted(Comparator
                        .comparing((ProfilEtablissement e) -> !Villes.memeVille(e.getVille(), ville))
                        .thenComparing(ProfilEtablissement::getNomEtablissement, String.CASE_INSENSITIVE_ORDER))
                .map(e -> EtablissementResponse.builder()
                        .id(e.getId())
                        .nom(e.getNomEtablissement())
                        .type(e.getTypeEtablissement().name())
                        .ville(e.getVille())
                        .adresse(e.getAdresse())
                        .telephone(e.getTelephone())
                        .build())
                .toList();
    }

    public List<CreneauResponse> creneaux(Long etablissementId, LocalDate jour) {
        ProfilEtablissement etablissement = profilEtablissementRepository.findById(etablissementId)
                .orElseThrow(() -> new RessourceNonTrouveeException("Établissement introuvable"));
        Map<String, Long> pris = rendezVousDonRepository
                .findByProfilEtablissementAndDateRendezVousAndStatutIn(etablissement, jour, SuiviDemandeService.A_VENIR).stream()
                .collect(Collectors.groupingBy(RendezVousDon::getCreneauHoraire, Collectors.counting()));

        LocalDateTime maintenant = LocalDateTime.now(horloge);
        List<CreneauResponse> creneaux = new ArrayList<>();
        for (LocalTime heure = PREMIER_CRENEAU; !heure.isAfter(DERNIER_CRENEAU); heure = heure.plusMinutes(30)) {
            if (!jour.atTime(heure).isAfter(maintenant)) continue;
            int restantes = placesParCreneau - pris.getOrDefault(heure.toString(), 0L).intValue();
            if (restantes > 0) creneaux.add(new CreneauResponse(heure.toString(), restantes));
        }
        return creneaux;
    }

    @Transactional
    public RendezVousResponse prendreRendezVous(Utilisateur utilisateur, RendezVousRequest req) {
        ProfilDonneur profil = profilDe(utilisateur);
        LocalDate aujourdhui = LocalDate.now(horloge);
        LocalDate jour = req.getDateRendezVous();

        if (jour.isBefore(aujourdhui)) throw new RegleMetierException("Choisissez une date à venir");
        if (jour.isAfter(aujourdhui.plusDays(JOURS_RESERVABLES))) {
            throw new RegleMetierException("Les rendez-vous se prennent au plus " + JOURS_RESERVABLES + " jours à l'avance");
        }
        if (rendezVousDonRepository.existsByProfilDonneurAndStatutInAndDateRendezVousGreaterThanEqual(
                profil, SuiviDemandeService.A_VENIR, aujourdhui)) {
            throw new RegleMetierException("Vous avez déjà un rendez-vous à venir. Annulez-le pour en prendre un autre.");
        }
        Eligibilite eligibilite = eligibiliteService.le(profil, jour);
        if (!eligibilite.eligible()) throw new RegleMetierException(eligibilite.motif());

        ProfilEtablissement etablissement = profilEtablissementRepository.findVerrouilleById(req.getProfilEtablissementId())
                .orElseThrow(() -> new RessourceNonTrouveeException("Établissement introuvable"));
        if (etablissement.getStatutValidation() != StatutValidation.VALIDE || !etablissement.getUtilisateur().peutSeConnecter()) {
            throw new RegleMetierException("Cet établissement ne reçoit pas de donneurs pour le moment");
        }
        if (creneaux(etablissement.getId(), jour).stream().noneMatch(c -> c.getHeure().equals(req.getCreneauHoraire()))) {
            throw new RegleMetierException("Ce créneau n'est plus disponible, choisissez-en un autre");
        }
        DemandeUrgente demande = req.getDemandeUrgenteId() == null ? null
                : demandePour(profil, etablissement, req.getDemandeUrgenteId(), jour);

        RendezVousDon rdv = rendezVousDonRepository.save(RendezVousDon.builder()
                .profilDonneur(profil)
                .profilEtablissement(etablissement)
                .demandeUrgente(demande)
                .dateRendezVous(jour)
                .creneauHoraire(req.getCreneauHoraire())
                .statut(StatutRendezVous.PLANIFIE)
                .dateCreation(LocalDateTime.now(horloge))
                .viaPartage(demande != null && req.isViaPartage())
                .build());

        notificationService.creer(etablissement.getUtilisateur(),
                "Nouveau donneur le " + jour.format(JOUR) + " à " + rdv.getCreneauHoraire()
                        + (demande != null ? " pour la demande " + demande.getGroupeSanguinRecherche().getLibelle() : "") + ".",
                TypeNotification.RENDEZ_VOUS, "/etablissement/rendez-vous");
        return RendezVousMapper.versDto(rdv);
    }

    private DemandeUrgente demandePour(ProfilDonneur profil, ProfilEtablissement etablissement, Long demandeId, LocalDate jour) {
        DemandeUrgente demande = demandeUrgenteRepository.findVerrouilleeById(demandeId)
                .orElseThrow(() -> new RessourceNonTrouveeException("Demande introuvable"));
        if (!demande.getProfilEtablissement().getId().equals(etablissement.getId())) {
            throw new RegleMetierException("Cette demande concerne un autre établissement");
        }
        if (!suiviDemandeService.estOuverte(demande)) throw new RegleMetierException("Cette demande est close. Merci !");
        if (jour.isAfter(demande.getDateLimite().toLocalDate())) {
            throw new RegleMetierException("Cette demande doit être satisfaite avant le " + demande.getDateLimite().format(JOUR));
        }
        // Groupe inconnu accepté : il sera testé sur place, et le don comptera s'il est compatible
        if (profil.getGroupeSanguin() != null && !profil.getGroupeSanguin().peutDonnerA(demande.getGroupeSanguinRecherche())) {
            throw new RegleMetierException("Votre groupe " + profil.getGroupeSanguin().getLibelle()
                    + " n'est pas compatible avec cette demande. Vous pouvez la partager ou donner pour la réserve.");
        }
        if (suiviDemandeService.avancement(demande).manquants() == 0) {
            throw new RegleMetierException("Tous les donneurs nécessaires sont déjà inscrits. Merci !");
        }
        return demande;
    }

    public List<RendezVousResponse> rendezVous(Utilisateur utilisateur) {
        return rendezVousDonRepository.findByProfilDonneurOrderByDateRendezVousDesc(profilDe(utilisateur)).stream()
                .map(RendezVousMapper::versDto).toList();
    }

    @Transactional
    public void annulerRendezVous(Utilisateur utilisateur, Long rendezVousId) {
        ProfilDonneur profil = profilDe(utilisateur);
        RendezVousDon rdv = rendezVousDonRepository.findById(rendezVousId)
                .orElseThrow(() -> new RessourceNonTrouveeException("Rendez-vous introuvable"));

        if (!rdv.getProfilDonneur().getId().equals(profil.getId())) {
            throw new RegleMetierException("Ce rendez-vous ne vous appartient pas");
        }
        if (!SuiviDemandeService.A_VENIR.contains(rdv.getStatut())) {
            throw new RegleMetierException("Ce rendez-vous ne peut plus être annulé");
        }
        rdv.setStatut(StatutRendezVous.ANNULE);
        rendezVousDonRepository.save(rdv);
        notificationService.creer(rdv.getProfilEtablissement().getUtilisateur(),
                "Le donneur du " + rdv.getDateRendezVous().format(JOUR) + " à " + rdv.getCreneauHoraire() + " a annulé.",
                TypeNotification.RENDEZ_VOUS, "/etablissement/rendez-vous");
    }

    public List<DonResponse> historiqueDons(Utilisateur utilisateur) {
        return donRepository.findByProfilDonneurOrderByDateDonDesc(profilDe(utilisateur)).stream()
                .map(RendezVousMapper::versDto).toList();
    }
}
