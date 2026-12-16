package com.bloodzone.config;

import com.bloodzone.entity.*;
import com.bloodzone.entity.enums.*;
import com.bloodzone.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Crée trois comptes de démonstration (un par rôle) au premier démarrage,
 * pour permettre de tester rapidement l'application sans passer par l'inscription.
 * Mots de passe : voir README. Ils sont publics : ces comptes ne doivent exister qu'en local.
 */
@Component
@Profile("local")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UtilisateurRepository utilisateurRepository;
    private final ProfilDonneurRepository profilDonneurRepository;
    private final ProfilEtablissementRepository profilEtablissementRepository;
    private final StockSangRepository stockSangRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (utilisateurRepository.count() > 0) return;

        // Coordinateur
        Utilisateur coordinateur = utilisateurRepository.save(Utilisateur.builder()
                .nom("Aïcha Coordinatrice")
                .email("coordinateur@bloodzone.fr")
                .motDePasse(passwordEncoder.encode("Coordo123!"))
                .methodeConnexion(MethodeConnexion.EMAIL)
                .role(Role.COORDINATEUR)
                .compteActif(true)
                .dateCreation(LocalDateTime.now())
                .build());

        // Donneur
        Utilisateur donneurUser = utilisateurRepository.save(Utilisateur.builder()
                .nom("Karim Donneur")
                .email("donneur@bloodzone.fr")
                .motDePasse(passwordEncoder.encode("Donneur123!"))
                .methodeConnexion(MethodeConnexion.EMAIL)
                .role(Role.DONNEUR)
                .compteActif(true)
                .dateCreation(LocalDateTime.now())
                .build());
        profilDonneurRepository.save(ProfilDonneur.builder()
                .utilisateur(donneurUser)
                .groupeSanguin(GroupeSanguin.O_POSITIF)
                .dateNaissance(LocalDate.of(1995, 4, 12))
                .ville("Paris")
                .telephone("0600000000")
                .dateDernierDon(LocalDate.now().minusDays(120))
                .build());

        // Établissement
        Utilisateur etabUser = utilisateurRepository.save(Utilisateur.builder()
                .nom("Responsable Hôpital Saint-Louis")
                .email("etablissement@bloodzone.fr")
                .motDePasse(passwordEncoder.encode("Etablissement123!"))
                .methodeConnexion(MethodeConnexion.EMAIL)
                .role(Role.ETABLISSEMENT)
                .compteActif(true)
                .dateCreation(LocalDateTime.now())
                .build());
        ProfilEtablissement profilEtab = profilEtablissementRepository.save(ProfilEtablissement.builder()
                .utilisateur(etabUser)
                .nomEtablissement("Hôpital Saint-Louis")
                .typeEtablissement(TypeEtablissement.HOPITAL)
                .ville("Paris")
                .adresse("1 Avenue Claude Vellefaux, 75010 Paris")
                .telephone("0140000000")
                .statutValidation(StatutValidation.VALIDE)
                .build());

        for (GroupeSanguin g : GroupeSanguin.values()) {
            stockSangRepository.save(StockSang.builder()
                    .profilEtablissement(profilEtab)
                    .groupeSanguin(g)
                    .quantitePoches((int) (Math.random() * 30) + 5)
                    .dateMiseAJour(LocalDateTime.now())
                    .build());
        }
    }
}
