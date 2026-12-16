package com.bloodzone;

import com.bloodzone.dto.etablissement.DonCreateRequest;
import com.bloodzone.entity.ProfilDonneur;
import com.bloodzone.entity.RendezVousDon;
import com.bloodzone.entity.enums.GroupeSanguin;
import com.bloodzone.entity.enums.StatutRendezVous;
import com.bloodzone.exception.RegleMetierException;
import com.bloodzone.repository.*;
import com.bloodzone.service.EtablissementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = {
        "spring.profiles.active=local", "GOOGLE_CLIENT_ID=x", "GOOGLE_CLIENT_SECRET=x",
        "spring.datasource.url=jdbc:h2:mem:dons;MODE=PostgreSQL"})
@Transactional
class EnregistrementDonTest {

    @Autowired EtablissementService service;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired ProfilDonneurRepository donneurs;
    @Autowired ProfilEtablissementRepository etablissements;
    @Autowired RendezVousDonRepository rendezVous;
    @Autowired StockSangRepository stocks;
    @Autowired DonRepository dons;

    private ProfilDonneur donneur;
    private RendezVousDon rdv;

    @BeforeEach
    void preparer() {
        donneur = donneurs.findByUtilisateur(utilisateurs.findByEmail("donneur@bloodzone.fr").orElseThrow()).orElseThrow();
        var etablissement = etablissements.findByUtilisateur(etablissementUser()).orElseThrow();
        rdv = rendezVous.save(RendezVousDon.builder().profilDonneur(donneur).profilEtablissement(etablissement)
                .dateRendezVous(LocalDate.now()).creneauHoraire("09:00").statut(StatutRendezVous.CONFIRME).build());
    }

    private com.bloodzone.entity.Utilisateur etablissementUser() {
        return utilisateurs.findByEmail("etablissement@bloodzone.fr").orElseThrow();
    }

    private int stock(GroupeSanguin groupe) {
        return stocks.findByProfilEtablissementAndGroupeSanguin(rdv.getProfilEtablissement(), groupe).orElseThrow().getQuantitePoches();
    }

    @Test
    void refuseLeDonSiLeGroupeEstInconnu() {
        donneur.setGroupeSanguin(null);
        int avant = stock(GroupeSanguin.O_POSITIF);

        assertThatThrownBy(() -> service.enregistrerDon(etablissementUser(), new DonCreateRequest(rdv.getId(), 450)))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("Groupe sanguin");

        assertThat(dons.count()).isZero();
        assertThat(stock(GroupeSanguin.O_POSITIF)).isEqualTo(avant);
        assertThat(rdv.getStatut()).isEqualTo(StatutRendezVous.CONFIRME);
    }

    @Test
    void enregistreLeDonSousLeGroupeDuDonneur() {
        donneur.setGroupeSanguin(GroupeSanguin.A_NEGATIF);
        int avant = stock(GroupeSanguin.A_NEGATIF);

        service.enregistrerDon(etablissementUser(), new DonCreateRequest(rdv.getId(), 450));

        assertThat(dons.findAll()).singleElement()
                .satisfies(d -> assertThat(d.getGroupeSanguin()).isEqualTo(GroupeSanguin.A_NEGATIF));
        assertThat(stock(GroupeSanguin.A_NEGATIF)).isEqualTo(avant + 1);
    }
}
