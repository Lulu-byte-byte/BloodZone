package com.bloodzone.service;

import com.bloodzone.dto.commun.ProfilResponse;
import com.bloodzone.dto.commun.ProfilUpdateRequest;
import com.bloodzone.entity.ProfilDonneur;
import com.bloodzone.entity.ProfilEtablissement;
import com.bloodzone.entity.Utilisateur;
import com.bloodzone.entity.enums.GroupeSanguin;
import com.bloodzone.entity.enums.Role;
import com.bloodzone.repository.ProfilDonneurRepository;
import com.bloodzone.repository.ProfilEtablissementRepository;
import com.bloodzone.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfilService {

    private final UtilisateurRepository utilisateurRepository;
    private final ProfilDonneurRepository profilDonneurRepository;
    private final ProfilEtablissementRepository profilEtablissementRepository;

    public ProfilResponse consulter(Utilisateur utilisateur) {
        ProfilResponse.ProfilResponseBuilder builder = ProfilResponse.builder()
                .id(utilisateur.getId())
                .nom(utilisateur.getNom())
                .email(utilisateur.getEmail())
                .role(utilisateur.getRole().name())
                .methodeConnexion(utilisateur.getMethodeConnexion().name())
                .dateCreation(utilisateur.getDateCreation())
                .derniereConnexion(utilisateur.getDerniereConnexion());

        if (utilisateur.getRole() == Role.DONNEUR) {
            profilDonneurRepository.findByUtilisateur(utilisateur).ifPresent(p -> builder
                    .groupeSanguin(p.getGroupeSanguin() != null ? p.getGroupeSanguin().getLibelle() : null)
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
                    .statutValidation(p.getStatutValidation().name()));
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
            if (req.getGroupeSanguin() != null) profil.setGroupeSanguin(mapGroupeSanguin(req.getGroupeSanguin()));
            if (req.getDateNaissance() != null) profil.setDateNaissance(req.getDateNaissance());
            if (req.getVille() != null) profil.setVille(req.getVille());
            if (req.getTelephone() != null) profil.setTelephone(req.getTelephone());
            profilDonneurRepository.save(profil);
        } else if (utilisateur.getRole() == Role.ETABLISSEMENT) {
            ProfilEtablissement profil = profilEtablissementRepository.findByUtilisateur(utilisateur)
                    .orElseThrow(() -> new IllegalStateException("Profil établissement introuvable"));
            if (req.getNomEtablissement() != null) profil.setNomEtablissement(req.getNomEtablissement());
            if (req.getVille() != null) profil.setVille(req.getVille());
            if (req.getAdresse() != null) profil.setAdresse(req.getAdresse());
            if (req.getTelephone() != null) profil.setTelephone(req.getTelephone());
            profilEtablissementRepository.save(profil);
        }

        return consulter(utilisateur);
    }

    public static GroupeSanguin mapGroupeSanguin(String valeur) {
        for (GroupeSanguin g : GroupeSanguin.values()) {
            if (g.getLibelle().equalsIgnoreCase(valeur) || g.name().equalsIgnoreCase(valeur)) {
                return g;
            }
        }
        throw new IllegalArgumentException("Groupe sanguin invalide : " + valeur);
    }
}
