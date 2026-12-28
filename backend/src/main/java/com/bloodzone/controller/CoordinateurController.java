package com.bloodzone.controller;

import com.bloodzone.dto.compte.MessageContactResponse;
import com.bloodzone.service.ContactService;

import com.bloodzone.security.UtilisateurPrincipal;
import com.bloodzone.service.JournalService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.bloodzone.dto.coordinateur.*;
import com.bloodzone.dto.donneur.DemandeUrgenteResponse;
import com.bloodzone.service.CoordinateurService;
import com.bloodzone.service.AutorisationService;
import com.bloodzone.service.PhotoEtablissementService;
import com.bloodzone.dto.autorisation.DossierAutorisationResponse;
import com.bloodzone.dto.autorisation.MessageDossierRequest;
import com.bloodzone.dto.autorisation.PhotoAVerifierResponse;
import com.bloodzone.dto.autorisation.VerificationAutorisationRequest;
import com.bloodzone.entity.PieceAutorisation;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coordinateur")
@RequiredArgsConstructor
@Tag(name = "Coordinateur")
public class CoordinateurController {

    private final CoordinateurService coordinateurService;
    private final JournalService journalService;
    private final ContactService contactService;
    private final AutorisationService autorisationService;
    private final PhotoEtablissementService photoEtablissementService;

    @GetMapping("/messages")
    public ResponseEntity<List<MessageContactResponse>> messages() {
        return ResponseEntity.ok(contactService.lister());
    }

    @PutMapping("/messages/{id}/traite")
    public ResponseEntity<Void> messageTraite(@PathVariable Long id) {
        contactService.marquerTraite(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/tableau-de-bord")
    public ResponseEntity<TableauDeBordCoordinateurResponse> tableauDeBord() {
        return ResponseEntity.ok(coordinateurService.tableauDeBord());
    }

    @GetMapping("/utilisateurs")
    public ResponseEntity<List<UtilisateurResponse>> utilisateurs() {
        return ResponseEntity.ok(coordinateurService.listerUtilisateurs());
    }

    // ------------------------------------------------ Vérification de l'autorisation

    @GetMapping("/verifications")
    public ResponseEntity<List<DossierAutorisationResponse>> verifications() {
        return ResponseEntity.ok(autorisationService.aVerifier());
    }

    @GetMapping("/etablissements/{id}/dossier")
    public ResponseEntity<DossierAutorisationResponse> dossier(@PathVariable Long id) {
        return ResponseEntity.ok(autorisationService.dossier(id));
    }

    /**
     * Le document lui-même : jamais mis en cache, ouvert dans un bac à sable sans script,
     * et chaque ouverture est inscrite au journal de sécurité.
     */
    @GetMapping("/etablissements/{id}/autorisation")
    public ResponseEntity<byte[]> piece(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id) {
        PieceAutorisation piece = autorisationService.ouvrirPiece(principal.getUtilisateur(), id);
        String extension = switch (piece.getTypeContenu()) {
            case "application/pdf" -> "pdf";
            case "image/png" -> "png";
            default -> "jpg";
        };
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(piece.getTypeContenu()))
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename("autorisation." + extension).build().toString())
                .header("Content-Security-Policy", "sandbox; default-src 'none'; img-src 'self'; style-src 'unsafe-inline'")
                .header("X-Content-Type-Options", "nosniff")
                .body(piece.getContenu());
    }

    @PutMapping("/etablissements/{id}/valider")
    public ResponseEntity<Void> validerEtablissement(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id,
                                                     @RequestBody VerificationAutorisationRequest controles) {
        autorisationService.valider(principal.getUtilisateur(), id, controles);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/etablissements/{id}/autre-piece")
    public ResponseEntity<Void> demanderAutrePiece(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id,
                                                   @Valid @RequestBody MessageDossierRequest req) {
        autorisationService.demanderAutrePiece(principal.getUtilisateur(), id, req.getMessage());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/etablissements/{id}/rejeter")
    public ResponseEntity<Void> rejeterEtablissement(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id,
                                                     @Valid @RequestBody MessageDossierRequest req) {
        autorisationService.refuser(principal.getUtilisateur(), id, req.getMessage());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/photos")
    public ResponseEntity<List<PhotoAVerifierResponse>> photosAVerifier() {
        return ResponseEntity.ok(photoEtablissementService.aVerifier());
    }

    @GetMapping(value = "/etablissements/{id}/photo", produces = MediaType.IMAGE_JPEG_VALUE)
    public ResponseEntity<byte[]> photo(@PathVariable Long id) {
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).cacheControl(CacheControl.noStore())
                .body(photoEtablissementService.lirePourCoordinateur(id));
    }

    @PutMapping("/etablissements/{id}/photo/approuver")
    public ResponseEntity<Void> approuverPhoto(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id) {
        photoEtablissementService.approuver(principal.getUtilisateur(), id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/etablissements/{id}/photo")
    public ResponseEntity<Void> retirerPhoto(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id) {
        photoEtablissementService.retirerParCoordinateur(principal.getUtilisateur(), id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/utilisateurs/{id}/desactiver")
    public ResponseEntity<Void> desactiverUtilisateur(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id) {
        coordinateurService.desactiverUtilisateur(principal.getUtilisateur(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/demandes-urgentes")
    public ResponseEntity<List<DemandeUrgenteResponse>> demandesUrgentes() {
        return ResponseEntity.ok(coordinateurService.demandesUrgentesReseau());
    }

    @PostMapping("/alertes")
    public ResponseEntity<AlerteResponse> diffuserAlerte(@AuthenticationPrincipal UtilisateurPrincipal principal, @Valid @RequestBody AlerteRequest req) {
        return ResponseEntity.ok(coordinateurService.diffuserAlerte(principal.getUtilisateur(), req));
    }

    @PutMapping("/utilisateurs/{id}/reactiver")
    public ResponseEntity<Void> reactiverUtilisateur(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id) {
        coordinateurService.reactiverUtilisateur(principal.getUtilisateur(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/journal")
    public ResponseEntity<List<EvenementSecuriteResponse>> journal() {
        return ResponseEntity.ok(journalService.derniers());
    }
}
