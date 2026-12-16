package com.bloodzone.controller;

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

    @GetMapping("/tableau-de-bord")
    public ResponseEntity<TableauDeBordCoordinateurResponse> tableauDeBord() {
        return ResponseEntity.ok(coordinateurService.tableauDeBord());
    }

    @GetMapping("/utilisateurs")
    public ResponseEntity<List<UtilisateurResponse>> utilisateurs() {
        return ResponseEntity.ok(coordinateurService.listerUtilisateurs());
    }

    @PutMapping("/etablissements/{id}/valider")
    public ResponseEntity<Void> validerEtablissement(@PathVariable Long id) {
        coordinateurService.validerEtablissement(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/etablissements/{id}/rejeter")
    public ResponseEntity<Void> rejeterEtablissement(@PathVariable Long id) {
        coordinateurService.rejeterEtablissement(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/utilisateurs/{id}/desactiver")
    public ResponseEntity<Void> desactiverUtilisateur(@PathVariable Long id) {
        coordinateurService.desactiverUtilisateur(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/demandes-urgentes")
    public ResponseEntity<List<DemandeUrgenteResponse>> demandesUrgentes() {
        return ResponseEntity.ok(coordinateurService.demandesUrgentesReseau());
    }

    @PostMapping("/alertes")
    public ResponseEntity<AlerteResponse> diffuserAlerte(@Valid @RequestBody AlerteRequest req) {
        return ResponseEntity.ok(coordinateurService.diffuserAlerte(req));
    }

    @PutMapping("/utilisateurs/{id}/reactiver")
    public ResponseEntity<Void> reactiverUtilisateur(@PathVariable Long id) {
        coordinateurService.reactiverUtilisateur(id);
        return ResponseEntity.noContent().build();
    }
}
