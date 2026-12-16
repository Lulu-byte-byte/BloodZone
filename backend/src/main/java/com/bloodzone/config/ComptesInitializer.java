package com.bloodzone.config;

import com.bloodzone.entity.Utilisateur;
import com.bloodzone.entity.enums.MethodeConnexion;
import com.bloodzone.entity.enums.Role;
import com.bloodzone.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * Au démarrage, avant que le serveur accepte la première requête :
 * 1) désactive les comptes de démonstration qui ont encore leur mot de passe public,
 * 2) crée le premier coordinateur à partir des variables d'environnement.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ComptesInitializer implements SmartInitializingSingleton {

    private static final int LONGUEUR_MIN_MOT_DE_PASSE = 12;

    /** Identifiants publiés dans le README et l'historique Git : considérés comme compromis. */
    private static final Map<String, String> COMPTES_DEMO = Map.of(
            "coordinateur@bloodzone.fr", "Coordo123!",
            "donneur@bloodzone.fr", "Donneur123!",
            "etablissement@bloodzone.fr", "Etablissement123!");

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final Clock horloge;

    @Value("${app.coordinateur.email:}")
    private String emailCoordinateur;

    @Value("${app.coordinateur.mot-de-passe:}")
    private String motDePasseCoordinateur;

    @Override
    public void afterSingletonsInstantiated() {
        COMPTES_DEMO.forEach(this::desactiverSiMotDePassePublic);
        creerCoordinateur();
    }

    private void desactiverSiMotDePassePublic(String email, String motDePassePublic) {
        utilisateurRepository.findByEmail(email)
                .filter(u -> passwordEncoder.matches(motDePassePublic, u.getMotDePasse()))
                .ifPresent(u -> {
                    // Identifiants compromis : le mot de passe est remplacé et le compte suspendu
                    u.setMotDePasse(passwordEncoder.encode(UUID.randomUUID().toString()));
                    u.setCompteActif(false);
                    u.setSuspendu(true);
                    utilisateurRepository.save(u);
                    log.warn("Compte de démonstration désactivé : {}", email);
                });
    }

    private void creerCoordinateur() {
        if (emailCoordinateur.isBlank() || motDePasseCoordinateur.isBlank()) {
            log.warn("COORDINATEUR_EMAIL ou COORDINATEUR_MOT_DE_PASSE absent : aucun coordinateur créé");
            return;
        }
        if (utilisateurRepository.existsByEmailIgnoreCase(emailCoordinateur)) {
            log.info("Un compte existe déjà pour COORDINATEUR_EMAIL : aucun coordinateur créé");
            return;
        }
        if (motDePasseCoordinateur.length() < LONGUEUR_MIN_MOT_DE_PASSE) {
            throw new IllegalStateException("COORDINATEUR_MOT_DE_PASSE doit contenir au moins "
                    + LONGUEUR_MIN_MOT_DE_PASSE + " caractères");
        }
        utilisateurRepository.save(Utilisateur.builder()
                .nom("Coordinateur")
                .email(emailCoordinateur)
                .motDePasse(passwordEncoder.encode(motDePasseCoordinateur))
                .methodeConnexion(MethodeConnexion.EMAIL)
                .role(Role.COORDINATEUR)
                .compteActif(true)
                .dateCreation(LocalDateTime.now(horloge))
                .build());
        log.info("Compte coordinateur créé");
    }
}
