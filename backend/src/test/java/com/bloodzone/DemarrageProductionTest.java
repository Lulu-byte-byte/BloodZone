package com.bloodzone;

import com.bloodzone.entity.Utilisateur;
import com.bloodzone.entity.enums.MethodeConnexion;
import com.bloodzone.entity.enums.Role;
import com.bloodzone.config.ComptesInitializer;
import com.bloodzone.repository.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Démarre l'application avec la vraie configuration "prod", sur une base H2 en mémoire. */
class DemarrageProductionTest {

    private static final String CLE = "--JWT_SECRET=une-cle-de-test-suffisamment-longue-0123456789";

    private ConfigurableApplicationContext demarrer(String base, String... extra) {
        List<String> args = new ArrayList<>(List.of(
                "--spring.profiles.active=prod",
                "--server.port=0",
                "--DATABASE_URL=jdbc:h2:mem:" + base + ";MODE=PostgreSQL",
                "--DATABASE_USERNAME=sa", "--DATABASE_PASSWORD=",
                "--MAIL_USERNAME=x", "--MAIL_PASSWORD=x",
                "--GOOGLE_CLIENT_ID=x", "--GOOGLE_CLIENT_SECRET=x",
                "--spring.datasource.driver-class-name=org.h2.Driver",
                "--spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"));
        args.addAll(List.of(extra));
        return new SpringApplicationBuilder(BloodZoneApplication.class)
                .web(WebApplicationType.SERVLET).run(args.toArray(String[]::new));
    }

    @Test
    void aucunCompteDeDemoEnProduction() {
        try (var ctx = demarrer("vide", CLE)) {
            assertThat(ctx.getBean(UtilisateurRepository.class).count()).isZero();
        }
    }

    @Test
    void refuseDeDemarrerSansCleJwt() {
        assertThatThrownBy(() -> demarrer("sanscle")).hasStackTraceContaining("JWT_SECRET");
        assertThatThrownBy(() -> demarrer("clevide", "--JWT_SECRET=")).hasStackTraceContaining("JWT_SECRET");
    }

    @Test
    void creeLeCoordinateurEtDesactiveLeCompteDeDemo() {
        try (var ctx = demarrer("coordo", CLE, "--COORDINATEUR_EMAIL=dora@example.org",
                "--COORDINATEUR_MOT_DE_PASSE=motdepasse-solide")) {
            var depot = ctx.getBean(UtilisateurRepository.class);
            var encodeur = ctx.getBean(PasswordEncoder.class);
            var coordinateur = depot.findByEmail("dora@example.org").orElseThrow();
            assertThat(coordinateur.getRole()).isEqualTo(Role.COORDINATEUR);
            assertThat(coordinateur.isCompteActif()).isTrue();

            depot.save(compte("coordinateur@bloodzone.fr", encodeur.encode("Coordo123!")));
            depot.save(compte("donneur@bloodzone.fr", encodeur.encode("mot-de-passe-change")));
            ctx.getBean(ComptesInitializer.class).afterSingletonsInstantiated();

            var demo = depot.findByEmail("coordinateur@bloodzone.fr").orElseThrow();
            assertThat(demo.isCompteActif()).isFalse();
            assertThat(encodeur.matches("Coordo123!", demo.getMotDePasse())).isFalse();
            assertThat(depot.findByEmail("donneur@bloodzone.fr").orElseThrow().isCompteActif()).isTrue();
            assertThat(depot.count()).isEqualTo(3);
        }
    }

    private Utilisateur compte(String email, String hash) {
        return Utilisateur.builder().nom("Demo").email(email).motDePasse(hash)
                .methodeConnexion(MethodeConnexion.EMAIL).role(Role.DONNEUR)
                .compteActif(true).dateCreation(LocalDateTime.now()).build();
    }
}
