package com.bloodzone;

import com.bloodzone.dto.compte.MessageContactRequest;
import com.bloodzone.dto.compte.SuppressionCompteRequest;
import com.bloodzone.dto.donneur.RendezVousRequest;
import com.bloodzone.dto.etablissement.DemandeUrgenteCreateRequest;
import com.bloodzone.entity.*;
import com.bloodzone.entity.enums.*;
import com.bloodzone.exception.RegleMetierException;
import com.bloodzone.exception.TropDeTentativesException;
import com.bloodzone.repository.*;
import com.bloodzone.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "spring.profiles.active=local", "GOOGLE_CLIENT_ID=x", "GOOGLE_CLIENT_SECRET=x",
        "spring.datasource.url=jdbc:h2:mem:compte;MODE=PostgreSQL"})
@Transactional
class CompteEtContactTest {

    private static final LocalDate JOUR = LocalDate.of(2026, 12, 21);

    @TestConfiguration
    static class Horloge {
        @Bean
        @Primary
        Clock horlogeFixe() {
            return Clock.fixed(Instant.parse("2026-12-21T06:00:00Z"), ZoneId.of("Africa/Douala"));
        }
    }

    @Autowired CompteService comptes;
    @Autowired ContactService contact;
    @Autowired PublicService publics;
    @Autowired EtablissementService etablissements;
    @Autowired DonneurService donneurs;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired ProfilDonneurRepository profilsDonneurs;
    @Autowired ProfilEtablissementRepository profilsEtablissements;
    @Autowired RendezVousDonRepository rendezVous;
    @Autowired NotificationRepository notifications;
    @Autowired MessageContactRepository messages;
    @Autowired PasswordEncoder encodeur;

    private Utilisateur hopital;
    private ProfilEtablissement profilHopital;

    @BeforeEach
    void preparer() {
        hopital = utilisateur("hopital@test.cm", Role.ETABLISSEMENT);
        profilHopital = profilsEtablissements.save(ProfilEtablissement.builder().utilisateur(hopital).nomEtablissement("Hôpital")
                .typeEtablissement(TypeEtablissement.HOPITAL).ville("Yaoundé").statutValidation(StatutValidation.VALIDE).build());
    }

    private Utilisateur utilisateur(String email, Role role) {
        return utilisateurs.save(Utilisateur.builder().nom(email).email(email).motDePasse(encodeur.encode("motdepasse-solide"))
                .role(role).methodeConnexion(MethodeConnexion.EMAIL).compteActif(true).dateCreation(LocalDateTime.now()).build());
    }

    @Test
    void supprimerSonCompteEffaceLesDonneesEtLibereLeRendezVous() {
        Utilisateur awa = utilisateur("awa@test.cm", Role.DONNEUR);
        profilsDonneurs.save(ProfilDonneur.builder().utilisateur(awa).groupeSanguin(GroupeSanguin.O_NEGATIF).ville("yaounde")
                .telephone("690000000").dateNaissance(LocalDate.of(1995, 1, 1)).build());
        var demande = etablissements.publierDemandeUrgente(hopital, DemandeUrgenteCreateRequest.builder()
                .groupeSanguinRecherche("O+").quantiteNecessaire(1).niveauUrgence("MOYENNE").dateLimite(JOUR.plusDays(3).atTime(20, 0)).build());
        Long rdv = donneurs.prendreRendezVous(awa, RendezVousRequest.builder().profilEtablissementId(profilHopital.getId())
                .demandeUrgenteId(demande.getId()).dateRendezVous(JOUR.plusDays(1)).creneauHoraire("08:00").build()).getId();
        assertThat(publics.demandesOuvertes()).isEmpty();

        assertThatThrownBy(() -> comptes.supprimer(awa, new SuppressionCompteRequest("motdepasse-solide", "oui")))
                .isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> comptes.supprimer(awa, new SuppressionCompteRequest("faux", "SUPPRIMER")))
                .hasMessageContaining("Mot de passe");
        comptes.supprimer(awa, new SuppressionCompteRequest("motdepasse-solide", "SUPPRIMER"));

        Utilisateur efface = utilisateurs.findById(awa.getId()).orElseThrow();
        assertThat(efface.getNom()).isEqualTo("Compte supprimé");
        assertThat(efface.getEmail()).doesNotContain("awa");
        assertThat(efface.peutSeConnecter()).isFalse();
        assertThat(utilisateurs.findByEmailIgnoreCase("awa@test.cm")).isEmpty();
        ProfilDonneur profil = profilsDonneurs.findByUtilisateur(efface).orElseThrow();
        assertThat(profil.getTelephone()).isNull();
        assertThat(profil.getDateNaissance()).isNull();
        assertThat(rendezVous.findById(rdv).orElseThrow().getStatut()).isEqualTo(StatutRendezVous.ANNULE);
        // La place libérée remet la demande en avant
        assertThat(publics.demandesOuvertes()).hasSize(1);
    }

    @Test
    void unHopitalNePeutPasSupprimerSonCompteSeul() {
        assertThatThrownBy(() -> comptes.supprimer(hopital, new SuppressionCompteRequest("motdepasse-solide", "SUPPRIMER")))
                .hasMessageContaining("coordinateur");
    }

    @Test
    void leMessageDeContactArriveChezLeCoordinateurEtLesRobotsSontFreines() {
        Utilisateur coordo = utilisateur("coordo@test.cm", Role.COORDINATEUR);
        contact.envoyer(new MessageContactRequest("Ngo", "ngo@test.cm", "Partenariat", "Notre hôpital voudrait rejoindre le réseau.", null), "1.1.1.1");
        assertThat(messages.count()).isEqualTo(1);
        assertThat(notifications.countByUtilisateurAndLueFalse(coordo)).isEqualTo(1);

        contact.envoyer(new MessageContactRequest("Robot", "r@test.cm", "Promo", "Achetez maintenant chez nous !", "http://spam"), "2.2.2.2");
        assertThat(messages.count()).isEqualTo(1);

        for (int i = 0; i < 4; i++) {
            contact.envoyer(new MessageContactRequest("Ngo", "ngo@test.cm", "Suite", "Un message de plus pour tester.", null), "1.1.1.1");
        }
        assertThatThrownBy(() -> contact.envoyer(new MessageContactRequest("Ngo", "ngo@test.cm", "Encore", "Encore un message de trop.", null), "1.1.1.1"))
                .isInstanceOf(TropDeTentativesException.class);
    }
}
