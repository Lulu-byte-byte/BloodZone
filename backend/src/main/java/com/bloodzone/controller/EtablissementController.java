package com.bloodzone.controller;

import com.bloodzone.dto.donneur.DemandeUrgenteResponse;
import com.bloodzone.dto.donneur.DonResponse;
import com.bloodzone.dto.donneur.RendezVousResponse;
import com.bloodzone.dto.etablissement.*;
import com.bloodzone.security.UtilisateurPrincipal;
import com.bloodzone.dto.autorisation.DossierAutorisationRequest;
import com.bloodzone.dto.autorisation.DossierAutorisationResponse;
import com.bloodzone.dto.commun.ProfilResponse;
import com.bloodzone.service.AutorisationService;
import com.bloodzone.service.EtablissementService;
import com.bloodzone.service.PhotoEtablissementService;
import com.bloodzone.service.ProfilService;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import com.bloodzone.entity.enums.StatutValidation;
import com.bloodzone.exception.RegleMetierException;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/etablissement")
@RequiredArgsConstructor
@Tag(name = "Établissement")
public class EtablissementController {

    private final EtablissementService etablissementService;
    private final AutorisationService autorisationService;
    private final PhotoEtablissementService photoEtablissementService;
    private final ProfilService profilService;

    // ------------------------------------------------ Accessibles avant la validation

    @GetMapping("/dossier")
    public ResponseEntity<DossierAutorisationResponse> dossier(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return ResponseEntity.ok(autorisationService.dossierDe(etablissementService.profilQuelconqueDe(principal.getUtilisateur())));
    }

    @PutMapping(value = "/dossier", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DossierAutorisationResponse> deposerDossier(@AuthenticationPrincipal UtilisateurPrincipal principal,
                                                                      @RequestPart("donnees") DossierAutorisationRequest donnees,
                                                                      @RequestPart("piece") MultipartFile piece) throws IOException {
        var profil = etablissementService.profilQuelconqueDe(principal.getUtilisateur());
        if (profil.getStatutValidation() == StatutValidation.REJETE) {
            throw new RegleMetierException("Ce dossier a été refusé. Contactez le coordinateur.");
        }
        autorisationService.deposer(profil, donnees, piece.getBytes());
        return ResponseEntity.ok(autorisationService.dossierDe(profil));
    }

    @GetMapping(value = "/photo", produces = MediaType.IMAGE_JPEG_VALUE)
    public ResponseEntity<byte[]> photo(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG)
                .body(photoEtablissementService.lirePropre(etablissementService.profilQuelconqueDe(principal.getUtilisateur())));
    }

    @PutMapping(value = "/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProfilResponse> changerPhoto(@AuthenticationPrincipal UtilisateurPrincipal principal,
                                                       @RequestParam("photo") MultipartFile photo) throws IOException {
        photoEtablissementService.enregistrer(etablissementService.profilQuelconqueDe(principal.getUtilisateur()), photo.getBytes());
        return ResponseEntity.ok(profilService.consulter(principal.getUtilisateur()));
    }

    @DeleteMapping("/photo")
    public ResponseEntity<ProfilResponse> supprimerPhoto(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        photoEtablissementService.supprimer(etablissementService.profilQuelconqueDe(principal.getUtilisateur()));
        return ResponseEntity.ok(profilService.consulter(principal.getUtilisateur()));
    }

    // ------------------------------------------------ Établissements validés

    @GetMapping("/tableau-de-bord")
    public ResponseEntity<TableauDeBordEtablissementResponse> tableauDeBord(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return ResponseEntity.ok(etablissementService.tableauDeBord(principal.getUtilisateur()));
    }

    @GetMapping("/stock")
    public ResponseEntity<List<StockSangResponse>> stock(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return ResponseEntity.ok(etablissementService.consulterStock(principal.getUtilisateur()));
    }

    @PutMapping("/stock/{groupeSanguin}")
    public ResponseEntity<StockSangResponse> mettreAJourStock(@AuthenticationPrincipal UtilisateurPrincipal principal,
                                                                @PathVariable String groupeSanguin,
                                                                @Valid @RequestBody StockSangUpdateRequest req) {
        return ResponseEntity.ok(etablissementService.mettreAJourStock(principal.getUtilisateur(), groupeSanguin, req));
    }

    @GetMapping("/demandes-urgentes")
    public ResponseEntity<List<DemandeUrgenteResponse>> mesDemandes(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return ResponseEntity.ok(etablissementService.mesDemandesUrgentes(principal.getUtilisateur()));
    }

    @PostMapping("/demandes-urgentes")
    public ResponseEntity<DemandeUrgenteResponse> publierDemande(@AuthenticationPrincipal UtilisateurPrincipal principal,
                                                           @Valid @RequestBody DemandeUrgenteCreateRequest req) {
        return ResponseEntity.ok(etablissementService.publierDemandeUrgente(principal.getUtilisateur(), req));
    }

    @PutMapping("/demandes-urgentes/{id}/cloturer")
    public ResponseEntity<Void> cloturerDemande(@AuthenticationPrincipal UtilisateurPrincipal principal,
                                                 @PathVariable Long id) {
        etablissementService.cloturerDemandeUrgente(principal.getUtilisateur(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/rendez-vous")
    public ResponseEntity<List<RendezVousResponse>> rendezVous(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return ResponseEntity.ok(etablissementService.listerRendezVous(principal.getUtilisateur()));
    }

    @PutMapping("/rendez-vous/{id}/confirmer")
    public ResponseEntity<RendezVousResponse> confirmerRendezVous(@AuthenticationPrincipal UtilisateurPrincipal principal,
                                                                    @PathVariable Long id,
                                                                    @Valid @RequestBody RendezVousConfirmerRequest req) {
        return ResponseEntity.ok(etablissementService.changerStatutRendezVous(principal.getUtilisateur(), id, req));
    }

    @PostMapping("/dons")
    public ResponseEntity<DonResponse> enregistrerDon(@AuthenticationPrincipal UtilisateurPrincipal principal,
                                                @Valid @RequestBody DonCreateRequest req) {
        return ResponseEntity.ok(etablissementService.enregistrerDon(principal.getUtilisateur(), req));
    }

    @GetMapping("/dons")
    public ResponseEntity<List<DonResponse>> dons(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return ResponseEntity.ok(etablissementService.dons(principal.getUtilisateur()));
    }

    @PutMapping("/dons/{id}/analyse")
    public ResponseEntity<DonResponse> analyse(@AuthenticationPrincipal UtilisateurPrincipal principal,
                                                 @PathVariable Long id, @Valid @RequestBody AnalyseRequest req) {
        return ResponseEntity.ok(etablissementService.enregistrerAnalyse(principal.getUtilisateur(), id, req.getConforme()));
    }
}
