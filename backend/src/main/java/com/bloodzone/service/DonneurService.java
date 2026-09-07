package com.bloodzone.service;

import com.bloodzone.dto.donneur.*;
import com.bloodzone.entity.*;
import com.bloodzone.entity.enums.*;
import com.bloodzone.exception.RegleMetierException;
import com.bloodzone.exception.RessourceNonTrouveeException;
import com.bloodzone.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DonneurService {

    private static final long DELAI_ELIGIBILITE_JOURS = 90;

    private final ProfilDonneurRepository profilDonneurRepository;
    private final ProfilEtablissementRepository profilEtablissementRepository;
    private final DemandeUrgenteRepository demandeUrgenteRepository;
    private final RendezVousDonRepository rendezVousDonRepository;
    private final DonRepository donRepository;

    private ProfilDonneur profilDe(Utilisateur utilisateur) {
        return profilDonneurRepository.findByUtilisateur(utilisateur)
                .orElseThrow(() -> new RessourceNonTrouveeException("Profil donneur introuvable"));
    }

    public TableauDeBordDonneurResponse tableauDeBord(Utilisateur utilisateur) {
        ProfilDonneur profil = profilDe(utilisateur);
        long totalDons = donRepository.countByProfilDonneur(profil);

        boolean eligible;
        LocalDate prochaineDate = null;
        if (profil.getDateDernierDon() == null) {
            eligible = true;
        } else {
            LocalDate seuil = profil.getDateDernierDon().plusDays(DELAI_ELIGIBILITE_JOURS);
            eligible = !seuil.isAfter(LocalDate.now());
            if (!eligible) prochaineDate = seuil;
        }

        long demandesActives = profil.getGroupeSanguin() != null
                ? demandeUrgenteRepository.findByGroupeSanguinRechercheAndStatut(profil.getGroupeSanguin(), StatutDemande.OUVERTE).size()
                : 0;

        return TableauDeBordDonneurResponse.builder()
                .totalDons(totalDons)
                .eligibleMaintenant(eligible)
                .prochaineDateEligibilite(prochaineDate)
                .viesSauvees(totalDons * 3)
                .demandesUrgentesActives(demandesActives)
                .groupeSanguin(profil.getGroupeSanguin() != null ? profil.getGroupeSanguin().getLibelle() : null)
                .build();
    }

    public List<DemandeUrgenteResponse> demandesUrgentes(Utilisateur utilisateur) {
        ProfilDonneur profil = profilDe(utilisateur);
        if (profil.getGroupeSanguin() == null) return List.of();

        return demandeUrgenteRepository.findByGroupeSanguinRechercheAndStatut(profil.getGroupeSanguin(), StatutDemande.OUVERTE)
                .stream().map(this::versDto).toList();
    }

    private DemandeUrgenteResponse versDto(DemandeUrgente d) {
        return DemandeUrgenteResponse.builder()
                .id(d.getId())
                .groupeSanguinRecherche(d.getGroupeSanguinRecherche().getLibelle())
                .quantiteNecessaire(d.getQuantiteNecessaire())
                .niveauUrgence(d.getNiveauUrgence().name())
                .description(d.getDescription())
                .dateCreation(d.getDateCreation())
                .dateLimite(d.getDateLimite())
                .statut(d.getStatut().name())
                .nomEtablissement(d.getProfilEtablissement().getNomEtablissement())
                .villeEtablissement(d.getProfilEtablissement().getVille())
                .profilEtablissementId(d.getProfilEtablissement().getId())
                .build();
    }

    @Transactional
    public RendezVousResponse prendreRendezVous(Utilisateur utilisateur, RendezVousRequest req) {
        ProfilDonneur profil = profilDe(utilisateur);
        ProfilEtablissement etablissement = profilEtablissementRepository.findById(req.getProfilEtablissementId())
                .orElseThrow(() -> new RessourceNonTrouveeException("Établissement introuvable"));

        DemandeUrgente demande = null;
        if (req.getDemandeUrgenteId() != null) {
            demande = demandeUrgenteRepository.findById(req.getDemandeUrgenteId())
                    .orElseThrow(() -> new RessourceNonTrouveeException("Demande urgente introuvable"));
        }

        RendezVousDon rdv = RendezVousDon.builder()
                .profilDonneur(profil)
                .profilEtablissement(etablissement)
                .demandeUrgente(demande)
                .dateRendezVous(req.getDateRendezVous())
                .creneauHoraire(req.getCreneauHoraire())
                .statut(StatutRendezVous.PLANIFIE)
                .build();
        rdv = rendezVousDonRepository.save(rdv);

        return versDtoRdv(rdv);
    }

    private RendezVousResponse versDtoRdv(RendezVousDon rdv) {
        return RendezVousResponse.builder()
                .id(rdv.getId())
                .nomDonneur(rdv.getProfilDonneur().getUtilisateur().getNom())
                .nomEtablissement(rdv.getProfilEtablissement().getNomEtablissement())
                .dateRendezVous(rdv.getDateRendezVous())
                .creneauHoraire(rdv.getCreneauHoraire())
                .statut(rdv.getStatut().name())
                .build();
    }

    @Transactional
    public void annulerRendezVous(Utilisateur utilisateur, Long rendezVousId) {
        ProfilDonneur profil = profilDe(utilisateur);
        RendezVousDon rdv = rendezVousDonRepository.findById(rendezVousId)
                .orElseThrow(() -> new RessourceNonTrouveeException("Rendez-vous introuvable"));

        if (!rdv.getProfilDonneur().getId().equals(profil.getId())) {
            throw new RegleMetierException("Ce rendez-vous ne vous appartient pas");
        }
        if (rdv.getStatut() == StatutRendezVous.EFFECTUE) {
            throw new RegleMetierException("Un rendez-vous déjà effectué ne peut pas être annulé");
        }

        rdv.setStatut(StatutRendezVous.ANNULE);
        rendezVousDonRepository.save(rdv);
    }

    public List<DonResponse> historiqueDons(Utilisateur utilisateur) {
        ProfilDonneur profil = profilDe(utilisateur);
        return donRepository.findByProfilDonneur(profil).stream()
                .map(d -> DonResponse.builder()
                        .id(d.getId())
                        .dateDon(d.getDateDon())
                        .quantiteMl(d.getQuantiteMl())
                        .groupeSanguin(d.getGroupeSanguin().getLibelle())
                        .statutValidation(d.getStatutValidation().name())
                        .nomEtablissement(d.getProfilEtablissement().getNomEtablissement())
                        .build())
                .toList();
    }
}
