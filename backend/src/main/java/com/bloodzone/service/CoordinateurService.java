package com.bloodzone.service;

import com.bloodzone.dto.coordinateur.*;
import com.bloodzone.dto.donneur.DemandeUrgenteResponse;
import com.bloodzone.entity.*;
import com.bloodzone.entity.enums.*;
import com.bloodzone.exception.RegleMetierException;
import com.bloodzone.exception.RessourceNonTrouveeException;
import com.bloodzone.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CoordinateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final ProfilDonneurRepository profilDonneurRepository;
    private final ProfilEtablissementRepository profilEtablissementRepository;
    private final StockSangRepository stockSangRepository;
    private final DonRepository donRepository;
    private final DemandeUrgenteRepository demandeUrgenteRepository;
    private final RendezVousDonRepository rendezVousDonRepository;
    private final NotificationService notificationService;
    private final SuiviDemandeService suiviDemandeService;
    private final EligibiliteService eligibiliteService;
    private final JournalService journal;
    private final Clock horloge;

    @Transactional(readOnly = true)
    public TableauDeBordCoordinateurResponse tableauDeBord() {
        LocalDate aujourdhui = LocalDate.now(horloge);
        List<ProfilDonneur> donneurs = profilDonneurRepository.findAll().stream()
                .filter(d -> d.getUtilisateur().peutSeConnecter()).toList();
        List<DemandeUrgente> demandes = demandeUrgenteRepository.findAll();

        Map<String, Long> repartition = new LinkedHashMap<>();
        Map<String, Long> stock = new LinkedHashMap<>();
        for (GroupeSanguin g : GroupeSanguin.values()) {
            repartition.put(g.getLibelle(), donneurs.stream().filter(d -> d.getGroupeSanguin() == g).count());
            stock.put(g.getLibelle(), 0L);
        }
        stockSangRepository.findAll().stream()
                .filter(s -> s.getProfilEtablissement().getStatutValidation() == StatutValidation.VALIDE
                        && s.getProfilEtablissement().getUtilisateur().peutSeConnecter())
                .forEach(s -> stock.merge(s.getGroupeSanguin().getLibelle(), (long) s.getQuantitePoches(), Long::sum));

        return TableauDeBordCoordinateurResponse.builder()
                .totalDonneurs(donneurs.size())
                .donneursEligibles(donneurs.stream().filter(d -> eligibiliteService.aujourdhui(d).eligible()).count())
                .totalEtablissementsActifs(profilEtablissementRepository.findByStatutValidation(StatutValidation.VALIDE).stream()
                        .filter(e -> e.getUtilisateur().peutSeConnecter()).count())
                .etablissementsEnAttente(profilEtablissementRepository.countByStatutValidation(StatutValidation.EN_ATTENTE))
                .totalDonsReseau(donRepository.countByDateDonBetweenAndStatutValidationNot(
                        aujourdhui.withDayOfYear(1), aujourdhui, StatutValidationDon.INVALIDE))
                .demandesUrgentesOuvertes(demandeUrgenteRepository.countByStatut(StatutDemande.OUVERTE))
                .tauxCouverture(tauxCouverture(demandes))
                .delaiMedianPremierDonneur(delaiMedianPremierDonneur(demandes))
                .donneursViaPartage(rendezVousDonRepository.countByViaPartageTrue())
                .repartitionParGroupeSanguin(repartition)
                .stockParGroupeSanguin(stock)
                .donsParMois(SerieMensuelle.compter(donRepository.findByDateDonGreaterThanEqual(SerieMensuelle.debut(aujourdhui)).stream()
                        .map(Don::getDateDon).toList(), aujourdhui))
                .build();
    }

    /** Une demande trop servie ne compense pas une demande sans réponse. */
    private Integer tauxCouverture(List<DemandeUrgente> demandes) {
        List<DemandeUrgenteResponse> suivis = suiviDemandeService.versDto(demandes);
        long demandees = suivis.stream().mapToLong(DemandeUrgenteResponse::getQuantiteNecessaire).sum();
        if (demandees == 0) return null;
        long obtenues = suivis.stream().mapToLong(d -> Math.min(d.getPochesRecueillies(), d.getQuantiteNecessaire())).sum();
        return (int) Math.round(100.0 * obtenues / demandees);
    }

    private Long delaiMedianPremierDonneur(List<DemandeUrgente> demandes) {
        if (demandes.isEmpty()) return null;
        Map<Long, LocalDateTime> premiers = rendezVousDonRepository.findByDemandeUrgenteIn(demandes).stream()
                .filter(r -> r.getDateCreation() != null)
                .collect(Collectors.toMap(r -> r.getDemandeUrgente().getId(), RendezVousDon::getDateCreation,
                        (a, b) -> a.isBefore(b) ? a : b));
        List<Long> delais = demandes.stream()
                .map(d -> premiers.containsKey(d.getId()) ? Duration.between(d.getDateCreation(), premiers.get(d.getId())).toMinutes() : null)
                .filter(Objects::nonNull).sorted().toList();
        if (delais.isEmpty()) return null;
        int milieu = delais.size() / 2;
        return delais.size() % 2 == 1 ? delais.get(milieu) : (delais.get(milieu - 1) + delais.get(milieu)) / 2;
    }

    public List<UtilisateurResponse> listerUtilisateurs() {
        Map<Long, ProfilEtablissement> etablissements = profilEtablissementRepository.findAll().stream()
                .collect(Collectors.toMap(e -> e.getUtilisateur().getId(), e -> e));
        Map<Long, ProfilDonneur> donneurs = profilDonneurRepository.findAll().stream()
                .collect(Collectors.toMap(d -> d.getUtilisateur().getId(), d -> d));
        return utilisateurRepository.findAll().stream()
                .map(u -> {
                    ProfilEtablissement e = etablissements.get(u.getId());
                    ProfilDonneur d = donneurs.get(u.getId());
                    return UtilisateurResponse.builder()
                            .id(u.getId())
                            .nom(u.getNom())
                            .email(u.getEmail())
                            .role(u.getRole().name())
                            .compteActif(u.isCompteActif())
                            .suspendu(u.estSuspendu())
                            .methodeConnexion(u.getMethodeConnexion().name())
                            .dateCreation(u.getDateCreation())
                            .derniereConnexion(u.getDerniereConnexion())
                            .statutValidationEtablissement(e != null ? e.getStatutValidation().name() : null)
                            .nomEtablissement(e != null ? e.getNomEtablissement() : null)
                            .ville(e != null ? e.getVille() : d != null ? d.getVille() : null)
                            .telephone(e != null ? e.getTelephone() : null)
                            .build();
                })
                .toList();
    }

    /** L'identifiant reçu est celui de l'utilisateur, comme dans la liste affichée. */
    private ProfilEtablissement etablissementDe(Long utilisateurId) {
        return profilEtablissementRepository.findByUtilisateurId(utilisateurId)
                .orElseThrow(() -> new RessourceNonTrouveeException("Établissement introuvable"));
    }

    @Transactional
    public void validerEtablissement(Utilisateur auteur, Long utilisateurId) {
        ProfilEtablissement profil = etablissementDe(utilisateurId);
        profil.setStatutValidation(StatutValidation.VALIDE);
        profilEtablissementRepository.save(profil);
        journal.noter(ActionSecurite.ETABLISSEMENT_VALIDE, auteur.getEmail(), profil.getNomEtablissement());
        notificationService.creer(profil.getUtilisateur(),
                "Bienvenue ! Votre établissement est validé. Commencez par saisir votre stock de sang.",
                TypeNotification.INFO, "/etablissement/stock");
    }

    @Transactional
    public void rejeterEtablissement(Utilisateur auteur, Long utilisateurId) {
        ProfilEtablissement profil = etablissementDe(utilisateurId);
        if (profil.getStatutValidation() == StatutValidation.VALIDE) {
            throw new RegleMetierException("Cet établissement est déjà validé. Suspendez son compte si nécessaire.");
        }
        profil.setStatutValidation(StatutValidation.REJETE);
        profilEtablissementRepository.save(profil);
        journal.noter(ActionSecurite.ETABLISSEMENT_REFUSE, auteur.getEmail(), profil.getNomEtablissement());
    }

    @Transactional
    public void desactiverUtilisateur(Utilisateur auteur, Long utilisateurId) {
        changerSuspension(auteur, utilisateurId, true);
    }

    @Transactional
    public void reactiverUtilisateur(Utilisateur auteur, Long utilisateurId) {
        changerSuspension(auteur, utilisateurId, false);
    }

    private void changerSuspension(Utilisateur auteur, Long utilisateurId, boolean suspendu) {
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new RessourceNonTrouveeException("Utilisateur introuvable"));
        if (utilisateur.getRole() == Role.COORDINATEUR) {
            throw new RegleMetierException("Un compte coordinateur ne peut pas être suspendu");
        }
        utilisateur.setSuspendu(suspendu);
        if (suspendu) utilisateur.revoquerSessions();
        utilisateurRepository.save(utilisateur);
        journal.noter(suspendu ? ActionSecurite.COMPTE_SUSPENDU : ActionSecurite.COMPTE_RETABLI, auteur.getEmail(), utilisateur.getEmail());
    }

    @Transactional(readOnly = true)
    public List<DemandeUrgenteResponse> demandesUrgentesReseau() {
        return suiviDemandeService.versDto(demandeUrgenteRepository.findAllByOrderByDateCreationDesc());
    }

    @Transactional
    public AlerteResponse diffuserAlerte(Utilisateur auteur, AlerteRequest req) {
        List<ProfilDonneur> donneurs = "TOUS".equalsIgnoreCase(req.getGroupeSanguin())
                ? profilDonneurRepository.findAll()
                : profilDonneurRepository.findByGroupeSanguinIn(List.of(ProfilService.mapGroupeSanguin(req.getGroupeSanguin())));
        List<ProfilDonneur> actifs = donneurs.stream().filter(d -> d.getUtilisateur().peutSeConnecter()).toList();
        actifs.forEach(d -> notificationService.creer(d.getUtilisateur(), req.getMessage().trim(), TypeNotification.ALERTE_GENERALE));
        journal.noter(ActionSecurite.ALERTE_DIFFUSEE, auteur.getEmail(), actifs.size() + " donneur(s)");
        return new AlerteResponse(actifs.size());
    }
}
