package com.bloodzone;

import com.bloodzone.dto.auth.InscriptionRequest;
import com.bloodzone.dto.autorisation.DossierAutorisationRequest;
import com.bloodzone.dto.autorisation.DossierAutorisationResponse;
import com.bloodzone.dto.autorisation.VerificationAutorisationRequest;
import com.bloodzone.dto.commun.ProfilUpdateRequest;
import com.bloodzone.dto.etablissement.DemandeUrgenteCreateRequest;
import com.bloodzone.entity.*;
import com.bloodzone.entity.enums.*;
import com.bloodzone.exception.RegleMetierException;
import com.bloodzone.exception.RessourceNonTrouveeException;
import com.bloodzone.repository.*;
import com.bloodzone.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** L'acte d'autorisation du ministère : dépôt, vérification en cinq points, autre pièce, délai des anciens. */
@SpringBootTest(properties = {
        "spring.profiles.active=local", "GOOGLE_CLIENT_ID=x", "GOOGLE_CLIENT_SECRET=x",
        "spring.datasource.url=jdbc:h2:mem:autorisation;MODE=PostgreSQL"})
@Transactional
class AutorisationTest {

    private static final byte[] PDF = "%PDF-1.7\n1 0 obj\n<<>>\nendobj\n%%EOF".getBytes(StandardCharsets.US_ASCII);
    private static final VerificationAutorisationRequest TOUT_COCHE = new VerificationAutorisationRequest(true, true, true, true, true);

    @TestConfiguration
    static class Horloge {
        @Bean
        @Primary
        Clock horlogeFixe() {
            return Clock.fixed(Instant.parse("2026-12-28T08:00:00Z"), ZoneId.of("Africa/Douala"));
        }
    }

    @Autowired AuthService auth;
    @Autowired AutorisationService autorisations;
    @Autowired EtablissementService etablissements;
    @Autowired PhotoEtablissementService photos;
    @Autowired ProfilService profils;
    @Autowired PublicService publics;
    @Autowired UtilisateurRepository utilisateurs;
    @Autowired ProfilEtablissementRepository profilsEtablissements;
    @Autowired PieceAutorisationRepository pieces;
    @Autowired EvenementSecuriteRepository journal;

    private Utilisateur coordinateur;

    @BeforeEach
    void preparer() {
        coordinateur = utilisateurs.save(Utilisateur.builder().nom("Coordo").email("coordo@test.cm").motDePasse("x")
                .role(Role.COORDINATEUR).methodeConnexion(MethodeConnexion.EMAIL).compteActif(true)
                .dateCreation(LocalDateTime.now()).build());
    }

    private InscriptionRequest inscription(String email) {
        InscriptionRequest req = new InscriptionRequest("Dr Mbarga", email, "motdepasse-solide", Role.ETABLISSEMENT,
                "Hôpital régional", "HOPITAL", "Bafoussam", "Centre-ville", "+237 233441200", null);
        req.setAutorisation(DossierAutorisationRequest.builder().statutJuridique("PUBLIC").numeroAutorisation("D-2011/045")
                .dateAutorisation(LocalDate.of(2011, 3, 4)).categorieAutorisation("Hôpital régional").declarationSurHonneur(true).build());
        return req;
    }

    /** Inscrit un établissement et active son compte, comme après la saisie du code. */
    private Utilisateur inscrire(String email) {
        auth.inscrire(inscription(email), PDF);
        Utilisateur u = utilisateurs.findByEmailIgnoreCase(email).orElseThrow();
        u.setCompteActif(true);
        return utilisateurs.save(u);
    }

    private ProfilEtablissement profil(Utilisateur u) {
        return profilsEtablissements.findByUtilisateur(u).orElseThrow();
    }

    private static byte[] png(int largeur, int hauteur) throws IOException {
        ByteArrayOutputStream sortie = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(largeur, hauteur, BufferedImage.TYPE_INT_RGB), "png", sortie);
        return sortie.toByteArray();
    }

    private DemandeUrgenteCreateRequest demande() {
        return DemandeUrgenteCreateRequest.builder().groupeSanguinRecherche("O-").quantiteNecessaire(2)
                .niveauUrgence("ELEVEE").dateLimite(LocalDateTime.of(2026, 12, 30, 20, 0)).build();
    }

    @Test
    void un_etablissement_ne_s_inscrit_pas_sans_la_copie_de_son_acte() {
        assertThatThrownBy(() -> auth.inscrire(inscription("sans-piece@test.cm")))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("acte");
        assertThat(utilisateurs.findByEmailIgnoreCase("sans-piece@test.cm")).isEmpty();
    }

    @Test
    void le_type_du_document_est_lu_dans_son_contenu() {
        InscriptionRequest req = inscription("faux@test.cm");
        assertThatThrownBy(() -> auth.inscrire(req, "<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8)))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("Format");
        InscriptionRequest sansDeclaration = inscription("faux2@test.cm");
        sansDeclaration.getAutorisation().setDeclarationSurHonneur(false);
        assertThatThrownBy(() -> auth.inscrire(sansDeclaration, PDF)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void le_coordinateur_valide_seulement_apres_les_cinq_controles() {
        Utilisateur hopital = inscrire("hrb@test.cm");
        ProfilEtablissement p = profil(hopital);
        assertThat(p.getStatutValidation()).isEqualTo(StatutValidation.EN_ATTENTE);
        assertThat(pieces.findById(p.getId())).get().extracting(PieceAutorisation::getTypeContenu).isEqualTo("application/pdf");

        // L'établissement en attente peut se connecter pour suivre son dossier, mais pas publier
        assertThat(auth.motifRefus(hopital)).isEmpty();
        assertThatThrownBy(() -> etablissements.publierDemandeUrgente(hopital, demande())).isInstanceOf(RegleMetierException.class);
        assertThat(autorisations.aVerifier()).extracting(DossierAutorisationResponse::getUtilisateurId).containsExactly(hopital.getId());

        assertThatThrownBy(() -> autorisations.valider(coordinateur, hopital.getId(), new VerificationAutorisationRequest(true, true, true, false, true)))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("cinq");

        autorisations.ouvrirPiece(coordinateur, hopital.getId());
        autorisations.valider(coordinateur, hopital.getId(), TOUT_COCHE);

        p = profil(hopital);
        assertThat(p.getStatutValidation()).isEqualTo(StatutValidation.VALIDE);
        assertThat(p.aAutorisationVerifiee()).isTrue();
        assertThat(autorisations.aVerifier()).isEmpty();
        assertThat(journal.findTop100ByOrderByDateActionDesc()).extracting(EvenementSecurite::getAction)
                .contains(ActionSecurite.AUTORISATION_DEPOSEE, ActionSecurite.AUTORISATION_CONSULTEE,
                        ActionSecurite.AUTORISATION_VERIFIEE, ActionSecurite.ETABLISSEMENT_VALIDE);
        assertThat(etablissements.publierDemandeUrgente(hopital, demande()).getId()).isNotNull();
        assertThat(publics.etablissements()).singleElement().satisfies(e -> {
            assertThat(e.isAutorisationVerifiee()).isTrue();
            assertThat(e.getDemandesOuvertes()).isEqualTo(1);
            assertThat(e.getDemandesUrgentes()).isEqualTo(1);
        });
    }

    @Test
    void une_autre_piece_peut_etre_demandee_puis_renvoyee() {
        Utilisateur hopital = inscrire("clinique@test.cm");
        autorisations.demanderAutrePiece(coordinateur, hopital.getId(), "La page 2 avec le cachet est illisible.");
        assertThat(autorisations.aVerifier()).isEmpty();
        assertThat(autorisations.dossierDe(profil(hopital)).isPieceDemandee()).isTrue();

        autorisations.deposer(profil(hopital), inscription("x@test.cm").getAutorisation(), PDF);
        assertThat(autorisations.dossierDe(profil(hopital)).isPieceDemandee()).isFalse();
        assertThat(autorisations.aVerifier()).hasSize(1);

        autorisations.refuser(coordinateur, hopital.getId(), "Cet acte ne correspond pas à l'établissement.");
        assertThat(profil(hopital).getStatutValidation()).isEqualTo(StatutValidation.REJETE);
        assertThat(auth.motifRefus(hopital)).isPresent();
        assertThatThrownBy(() -> autorisations.valider(coordinateur, hopital.getId(), TOUT_COCHE)).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void les_etablissements_deja_valides_ont_trente_jours() {
        Utilisateur ancien = utilisateurs.save(Utilisateur.builder().nom("Ancien").email("ancien@test.cm").motDePasse("x")
                .role(Role.ETABLISSEMENT).methodeConnexion(MethodeConnexion.EMAIL).compteActif(true).dateCreation(LocalDateTime.now()).build());
        ProfilEtablissement p = profilsEtablissements.save(ProfilEtablissement.builder().utilisateur(ancien).nomEtablissement("Ancien")
                .typeEtablissement(TypeEtablissement.HOPITAL).ville("Douala").statutValidation(StatutValidation.VALIDE).build());

        assertThat(autorisations.accorderDelaiAuxExistants()).isEqualTo(1);
        assertThat(autorisations.accorderDelaiAuxExistants()).isZero();
        assertThat(profil(ancien).getDateLimiteAutorisation()).isEqualTo(LocalDateTime.of(2027, 1, 27, 9, 0));
        assertThat(etablissements.publierDemandeUrgente(ancien, demande()).getId()).isNotNull();

        p = profil(ancien);
        p.setDateLimiteAutorisation(LocalDateTime.of(2026, 12, 1, 0, 0));
        profilsEtablissements.save(p);
        assertThatThrownBy(() -> etablissements.publierDemandeUrgente(ancien, demande()))
                .isInstanceOf(RegleMetierException.class).hasMessageContaining("Mon dossier");
    }

    @Test
    void la_photo_et_le_repere_sont_montres_seulement_pour_un_etablissement_valide() throws IOException {
        Utilisateur hopital = inscrire("photo@test.cm");
        ProfilEtablissement p = profil(hopital);
        photos.enregistrer(p, png(2000, 1000));
        assertThatThrownBy(() -> photos.lirePublique(p.getId())).isInstanceOf(RessourceNonTrouveeException.class);

        autorisations.valider(coordinateur, hopital.getId(), TOUT_COCHE);
        ProfilUpdateRequest fiche = new ProfilUpdateRequest();
        fiche.setRepere("Entrée des urgences, portail bleu");
        fiche.setHoraires("Lundi au samedi, 7 h 30 à 15 h");
        profils.mettreAJour(hopital, fiche);

        assertThatThrownBy(() -> photos.lirePublique(p.getId())).isInstanceOf(RessourceNonTrouveeException.class);
        assertThat(photos.aVerifier()).extracting(com.bloodzone.dto.autorisation.PhotoAVerifierResponse::utilisateurId).containsExactly(hopital.getId());
        photos.approuver(coordinateur, hopital.getId());
        assertThat(photos.aVerifier()).isEmpty();

        BufferedImage image = ImageIO.read(new java.io.ByteArrayInputStream(photos.lirePublique(p.getId())));
        assertThat(image.getWidth()).isEqualTo(1280);
        assertThat(image.getHeight()).isEqualTo(960);
        assertThat(publics.etablissements()).singleElement().satisfies(e -> {
            assertThat(e.getPhotoMiseAJour()).isNotNull();
            assertThat(e.getRepere()).isEqualTo("Entrée des urgences, portail bleu");
        });

        photos.retirerParCoordinateur(coordinateur, hopital.getId());
        assertThat(publics.etablissements().get(0).getPhotoMiseAJour()).isNull();
    }
}
