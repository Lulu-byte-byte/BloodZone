package com.bloodzone;

import com.bloodzone.dto.donneur.RendezVousRequest;
import com.bloodzone.dto.etablissement.DemandeUrgenteCreateRequest;
import com.bloodzone.dto.etablissement.DonCreateRequest;
import com.bloodzone.dto.etablissement.RendezVousConfirmerRequest;
import com.bloodzone.dto.etablissement.StockSangResponse;
import com.bloodzone.entity.*;
import com.bloodzone.entity.enums.*;
import com.bloodzone.exception.RegleMetierException;
import com.bloodzone.repository.*;
import com.bloodzone.service.DonneurService;
import com.bloodzone.service.EtablissementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** De la demande au stock, sur une vraie base : vérifie aussi les requêtes et les entités. */
@SpringBootTest(properties = {
        "spring.profiles.active=local", "GOOGLE_CLIENT_ID=x", "GOOGLE_CLIENT_SECRET=x",
        "spring.datasource.url=jdbc:h2:mem:parcours;MODE=PostgreSQL"})
@Transactional
class ParcoursDonTest {

    private static final LocalDate JOUR = LocalDate.of(2026, 12, 16);

    @TestConfiguration
    static class Horloge {
        @Bean
        @Primary
        Clock horlogeFixe() {
            return Clock.fixed(Instant.parse("2026-12-16T06:00:00Z"), ZoneId.of("Africa/Douala"));
        }
    }

    @Autowired EtablissementService etablissements;
    @Autowired DonneurService donneurs;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired ProfilDonneurRepository profilsDonneurs;
    @Autowired ProfilEtablissementRepository profilsEtablissements;
    @Autowired NotificationRepository notifications;
    @Autowired com.bloodzone.service.PublicService publics;

    private Utilisateur hopital;
    private ProfilEtablissement profilHopital;

    @BeforeEach
    void preparer() {
        hopital = utilisateur("hopital@test.cm", Role.ETABLISSEMENT);
        profilHopital = profilsEtablissements.save(ProfilEtablissement.builder().utilisateur(hopital).nomEtablissement("Hôpital")
                .typeEtablissement(TypeEtablissement.HOPITAL).ville("Yaoundé").statutValidation(StatutValidation.VALIDE).build());
    }

    private Utilisateur utilisateur(String email, Role role) {
        return utilisateurs.save(Utilisateur.builder().nom(email).email(email).motDePasse("x").role(role)
                .methodeConnexion(MethodeConnexion.EMAIL).compteActif(true).dateCreation(LocalDateTime.now()).build());
    }

    private Utilisateur donneur(String email, GroupeSanguin groupe) {
        Utilisateur u = utilisateur(email, Role.DONNEUR);
        profilsDonneurs.save(ProfilDonneur.builder().utilisateur(u).groupeSanguin(groupe).ville("yaounde")
                .dateNaissance(LocalDate.of(1995, 1, 1)).build());
        return u;
    }

    private int stock(String groupe) {
        return etablissements.consulterStock(hopital).stream().filter(s -> s.getGroupeSanguin().equals(groupe))
                .mapToInt(StockSangResponse::getQuantitePoches).sum();
    }

    @Test
    void laPocheNEntreEnStockQuApresAnalyse() {
        Utilisateur awa = donneur("awa@test.cm", GroupeSanguin.O_NEGATIF);
        Utilisateur ben = donneur("ben@test.cm", GroupeSanguin.A_POSITIF);
        var demande = etablissements.publierDemandeUrgente(hopital, DemandeUrgenteCreateRequest.builder()
                .groupeSanguinRecherche("O+").quantiteNecessaire(1).niveauUrgence("MOYENNE").dateLimite(JOUR.atTime(20, 0)).build());
        assertThat(notifications.countByUtilisateurAndLueFalse(awa)).isEqualTo(1);
        assertThat(notifications.countByUtilisateurAndLueFalse(ben)).isZero();

        RendezVousRequest reservation = RendezVousRequest.builder().profilEtablissementId(profilHopital.getId())
                .demandeUrgenteId(demande.getId()).dateRendezVous(JOUR).creneauHoraire("08:00").build();
        assertThatThrownBy(() -> donneurs.prendreRendezVous(ben, reservation)).isInstanceOf(RegleMetierException.class);
        Long rdv = donneurs.prendreRendezVous(awa, reservation).getId();
        etablissements.changerStatutRendezVous(hopital, rdv, new RendezVousConfirmerRequest("CONFIRME"));

        assertThatThrownBy(() -> etablissements.enregistrerDon(hopital, new DonCreateRequest(rdv, 450, null)))
                .hasMessageContaining("testé");
        Long don = etablissements.enregistrerDon(hopital, new DonCreateRequest(rdv, 450, "O-")).getId();
        assertThat(stock("O-")).isZero();
        assertThat(etablissements.mesDemandesUrgentes(hopital).get(0).getMotifCloture()).isEqualTo("COMPLETE");

        etablissements.enregistrerAnalyse(hopital, don, true);
        assertThat(stock("O-")).isEqualTo(1);
        assertThat(etablissements.tableauDeBord(hopital).getDonsCollectesMois()).isEqualTo(1);
        assertThat(donneurs.tableauDeBord(awa).getProchaineDateEligibilite()).isEqualTo(JOUR.plusDays(90));

        var stats = publics.statistiques();
        assertThat(stats.getDemandesCompletees()).isEqualTo(1);
        assertThat(stats.getVilles()).isEqualTo(1);
        assertThat(stats.getPochesCeMois()).isEqualTo(1);
        assertThat(stats.getDelaiMedianHeures()).as("pas de médiane sur une seule demande").isNull();
        var activite = publics.activite();
        assertThat(activite).extracting(a -> a.getType())
                .contains("RESERVATION", "DEMANDE_OUVERTE", "DEMANDE_COMPLETE");
        assertThat(activite).allSatisfy(a -> assertThat(a.getVille()).isEqualTo("Yaoundé"));
        assertThat(activite.toString()).doesNotContain("awa@test.cm");
    }
}
