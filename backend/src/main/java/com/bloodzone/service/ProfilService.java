package com.bloodzone.service;

import com.bloodzone.dto.commun.ProfilResponse;
import com.bloodzone.dto.commun.ProfilUpdateRequest;
import com.bloodzone.entity.ProfilDonneur;
import com.bloodzone.entity.ProfilEtablissement;
import com.bloodzone.entity.Utilisateur;
import com.bloodzone.entity.enums.GroupeSanguin;
import com.bloodzone.entity.enums.Role;
import com.bloodzone.exception.RegleMetierException;
import com.bloodzone.repository.ProfilDonneurRepository;
import com.bloodzone.repository.ProfilEtablissementRepository;
import com.bloodzone.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class ProfilService {

    private final UtilisateurRepository utilisateurRepository;
    private final ProfilDonneurRepository profilDonneurRepository;
    private final ProfilEtablissementRepository profilEtablissementRepository;
    private final PhotoService photoService;
    private final PhotoEtablissementService photoEtablissementService;
    private final Clock horloge;

    public ProfilResponse consulter(Utilisateur utilisateur) {
        ProfilResponse.ProfilResponseBuilder builder = ProfilResponse.builder()
                .id(utilisateur.getId())
                .nom(utilisateur.getNom())
                .email(utilisateur.getEmail())
                .role(utilisateur.getRole().name())
                .methodeConnexion(utilisateur.getMethodeConnexion().name())
                .dateCreation(utilisateur.getDateCreation())
                .derniereConnexion(utilisateur.getDerniereConnexion())
                .photoMiseAJour(photoService.dateMiseAJour(utilisateur).orElse(null));

        if (utilisateur.getRole() == Role.DONNEUR) {
            profilDonneurRepository.findByUtilisateur(utilisateur).ifPresent(p -> builder
                    .groupeSanguin(p.getGroupeSanguin() != null ? p.getGroupeSanguin().getLibelle() : null)
                    .groupeVerifie(p.aGroupeVerifie())
                    .alertesEmail(p.accepteAlertesEmail())
                    .dateNaissance(p.getDateNaissance())
                    .ville(p.getVille())
                    .telephone(p.getTelephone())
                    .dateDernierDon(p.getDateDernierDon()));
        } else if (utilisateur.getRole() == Role.ETABLISSEMENT) {
            profilEtablissementRepository.findByUtilisateur(utilisateur).ifPresent(p -> builder
                    .nomEtablissement(p.getNomEtablissement())
                    .typeEtablissement(p.getTypeEtablissement().name())
                    .ville(p.getVille())
                    .adresse(p.getAdresse())
                    .telephone(p.getTelephone())
                    .statutValidation(p.getStatutValidation().name())
                    .repere(p.getRepere())
                    .horaires(p.getHoraires())
                    .etablissementId(p.getId())
                    .autorisationVerifiee(p.aAutorisationVerifiee())
                    .photoEtablissementMiseAJour(photoEtablissementService.photoDe(p).map(x -> x.getDateMiseAJour()).orElse(null))
                    .photoEtablissementValidee(photoEtablissementService.photoDe(p).map(x -> x.estValidee()).orElse(false)));
        }

        return builder.build();
    }

    @Transactional
    public ProfilResponse mettreAJour(Utilisateur utilisateur, ProfilUpdateRequest req) {
        if (req.getNom() != null && !req.getNom().isBlank()) {
            utilisateur.setNom(req.getNom());
            utilisateurRepository.save(utilisateur);
        }

        if (utilisateur.getRole() == Role.DONNEUR) {
            ProfilDonneur profil = profilDonneurRepository.findByUtilisateur(utilisateur)
                    .orElseThrow(() -> new IllegalStateException("Profil donneur introuvable"));
            changerGroupe(profil, req.getGroupeSanguin());
            changerDates(profil, req);
            if (req.getAlertesEmail() != null) profil.setAlertesEmail(req.getAlertesEmail());
            if (req.getVille() != null) profil.setVille(req.getVille());
            if (req.getTelephone() != null) profil.setTelephone(req.getTelephone());
            profilDonneurRepository.save(profil);
        } else if (utilisateur.getRole() == Role.ETABLISSEMENT) {
            ProfilEtablissement profil = profilEtablissementRepository.findByUtilisateur(utilisateur)
                    .orElseThrow(() -> new IllegalStateException("Profil établissement introuvable"));
            if (req.getNomEtablissement() != null && !req.getNomEtablissement().isBlank()) profil.setNomEtablissement(req.getNomEtablissement());
            if (req.getVille() != null) profil.setVille(req.getVille());
            if (req.getAdresse() != null) profil.setAdresse(req.getAdresse());
            if (req.getTelephone() != null) profil.setTelephone(req.getTelephone());
            if (req.getRepere() != null) profil.setRepere(limiter(req.getRepere(), "Le point de repère"));
            if (req.getHoraires() != null) profil.setHoraires(limiter(req.getHoraires(), "Les horaires"));
            profilEtablissementRepository.save(profil);
        }

        return consulter(utilisateur);
    }

    private static String limiter(String texte, String champ) {
        String t = texte.trim();
        if (t.length() > 300) throw new RegleMetierException(champ + " ne doit pas dépasser 300 caractères");
        return t.isEmpty() ? null : t;
    }

    private void changerGroupe(ProfilDonneur profil, String groupe) {
        if (groupe == null) return;
        GroupeSanguin nouveau = groupe.isBlank() ? null : mapGroupeSanguin(groupe);
        if (nouveau == profil.getGroupeSanguin()) return;
        if (profil.aGroupeVerifie()) {
            throw new RegleMetierException("Votre groupe a été vérifié par une banque de sang, il ne peut plus être modifié");
        }
        profil.setGroupeSanguin(nouveau);
    }

    private void changerDates(ProfilDonneur profil, ProfilUpdateRequest req) {
        LocalDate aujourdhui = LocalDate.now(horloge);
        LocalDate naissance = req.getDateNaissance();
        if (naissance != null) {
            if (naissance.isAfter(aujourdhui) || naissance.isBefore(aujourdhui.minusYears(120))) {
                throw new RegleMetierException("Vérifiez votre date de naissance");
            }
            profil.setDateNaissance(naissance);
        }
        LocalDate dernierDon = req.getDateDernierDon();
        if (dernierDon != null && !dernierDon.equals(profil.getDateDernierDon())) {
            if (dernierDon.isAfter(aujourdhui)) throw new RegleMetierException("La date du dernier don ne peut pas être à venir");
            // Sert à déclarer un don fait ailleurs, pas à raccourcir le délai de sécurité
            if (profil.getDateDernierDon() != null && dernierDon.isBefore(profil.getDateDernierDon())) {
                throw new RegleMetierException("Un don plus récent est déjà enregistré");
            }
            profil.setDateDernierDon(dernierDon);
        }
    }

    public static GroupeSanguin mapGroupeSanguin(String valeur) {
        for (GroupeSanguin g : GroupeSanguin.values()) {
            if (g.getLibelle().equalsIgnoreCase(valeur) || g.name().equalsIgnoreCase(valeur)) {
                return g;
            }
        }
        throw new RegleMetierException("Groupe sanguin invalide");
    }
}
