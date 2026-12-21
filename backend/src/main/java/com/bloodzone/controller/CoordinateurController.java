package com.bloodzone.controller;

import com.bloodzone.dto.compte.MessageContactResponse;
import com.bloodzone.service.ContactService;

import com.bloodzone.security.UtilisateurPrincipal;
import com.bloodzone.service.JournalService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import com.bloodzone.dto.coordinateur.*;
import com.bloodzone.dto.donneur.DemandeUrgenteResponse;
import com.bloodzone.service.CoordinateurService;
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

    @PutMapping("/etablissements/{id}/valider")
    public ResponseEntity<Void> validerEtablissement(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id) {
        coordinateurService.validerEtablissement(principal.getUtilisateur(), id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/etablissements/{id}/rejeter")
    public ResponseEntity<Void> rejeterEtablissement(@AuthenticationPrincipal UtilisateurPrincipal principal, @PathVariable Long id) {
        coordinateurService.rejeterEtablissement(principal.getUtilisateur(), id);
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
