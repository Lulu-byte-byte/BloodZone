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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CoordinateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final ProfilDonneurRepository profilDonneurRepository;
    private final ProfilEtablissementRepository profilEtablissementRepository;
    private final DonRepository donRepository;
    private final DemandeUrgenteRepository demandeUrgenteRepository;
    private final NotificationService notificationService;

    public TableauDeBordCoordinateurResponse tableauDeBord() {
        long totalDonneurs = utilisateurRepository.countByRole(Role.DONNEUR);
        long totalEtablissementsActifs = profilEtablissementRepository.countByStatutValidation(StatutValidation.VALIDE);

        LocalDate debutAnnee = LocalDate.now().withDayOfYear(1);
        long totalDons = donRepository.countByDateDonBetween(debutAnnee, LocalDate.now());
        long demandesOuvertes = demandeUrgenteRepository.countByStatut(StatutDemande.OUVERTE);

        Map<String, Long> repartition = new LinkedHashMap<>();
        for (GroupeSanguin g : GroupeSanguin.values()) {
            repartition.put(g.getLibelle(), (long) profilDonneurRepository.findByGroupeSanguin(g).size());
        }

        return TableauDeBordCoordinateurResponse.builder()
                .totalDonneurs(totalDonneurs)
                .totalEtablissementsActifs(totalEtablissementsActifs)
                .totalDonsReseau(totalDons)
                .demandesUrgentesOuvertes(demandesOuvertes)
                .repartitionParGroupeSanguin(repartition)
                .build();
    }

    public List<UtilisateurResponse> listerUtilisateurs() {
        return utilisateurRepository.findAll().stream()
                .map(u -> {
                    String statutEtab = null;
                    if (u.getRole() == Role.ETABLISSEMENT) {
                        statutEtab = profilEtablissementRepository.findByUtilisateur(u)
                                .map(p -> p.getStatutValidation().name()).orElse(null);
                    }
                    return UtilisateurResponse.builder()
                            .id(u.getId())
                            .nom(u.getNom())
                            .email(u.getEmail())
                            .role(u.getRole().name())
                            .compteActif(u.isCompteActif())
                            .methodeConnexion(u.getMethodeConnexion().name())
                            .dateCreation(u.getDateCreation())
                            .statutValidationEtablissement(statutEtab)
                            .build();
                })
                .toList();
    }

    @Transactional
    public void validerEtablissement(Long etablissementId) {
        ProfilEtablissement profil = profilEtablissementRepository.findById(etablissementId)
                .orElseThrow(() -> new RessourceNonTrouveeException("Établissement introuvable"));
        profil.setStatutValidation(StatutValidation.VALIDE);
        profilEtablissementRepository.save(profil);
        notificationService.creer(profil.getUtilisateur(),
                "Votre établissement a été validé. Vous pouvez maintenant vous connecter.", TypeNotification.INFO);
    }

    @Transactional
    public void rejeterEtablissement(Long etablissementId) {
        ProfilEtablissement profil = profilEtablissementRepository.findById(etablissementId)
                .orElseThrow(() -> new RessourceNonTrouveeException("Établissement introuvable"));
        profil.setStatutValidation(StatutValidation.REJETE);
        profilEtablissementRepository.save(profil);
        notificationService.creer(profil.getUtilisateur(),
                "Votre demande d'inscription en tant qu'établissement a été rejetée.", TypeNotification.INFO);
    }

    @Transactional
    public void desactiverUtilisateur(Long utilisateurId) {
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new RessourceNonTrouveeException("Utilisateur introuvable"));
        if (utilisateur.getRole() == Role.COORDINATEUR) {
            throw new RegleMetierException("Un compte coordinateur ne peut pas être désactivé");
        }
        utilisateur.setCompteActif(false);
        utilisateurRepository.save(utilisateur);
    }

    public List<DemandeUrgenteResponse> demandesUrgentesReseau() {
        return demandeUrgenteRepository.findAll().stream()
                .map(d -> DemandeUrgenteResponse.builder()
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
                        .build())
                .toList();
    }

    @Transactional
    public void diffuserAlerte(AlerteRequest req) {
        List<ProfilDonneur> donneurs;
        if ("TOUS".equalsIgnoreCase(req.getGroupeSanguin())) {
            donneurs = profilDonneurRepository.findAll();
        } else {
            GroupeSanguin groupe = ProfilService.mapGroupeSanguin(req.getGroupeSanguin());
            donneurs = profilDonneurRepository.findByGroupeSanguin(groupe);
        }
        for (ProfilDonneur donneur : donneurs) {
            notificationService.creer(donneur.getUtilisateur(), req.getMessage(), TypeNotification.ALERTE_GENERALE);
        }
    }
}
