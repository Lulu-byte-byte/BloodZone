package com.bloodzone.controller;

import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import com.bloodzone.dto.donneur.*;
import com.bloodzone.security.UtilisateurPrincipal;
import com.bloodzone.service.DonneurService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/donneur")
@RequiredArgsConstructor
@Tag(name = "Donneur")
public class DonneurController {

    private final DonneurService donneurService;

    @GetMapping("/tableau-de-bord")
    public ResponseEntity<TableauDeBordDonneurResponse> tableauDeBord(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return ResponseEntity.ok(donneurService.tableauDeBord(principal.getUtilisateur()));
    }

    @GetMapping("/demandes-urgentes")
    public ResponseEntity<List<DemandeUrgenteResponse>> demandesUrgentes(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return ResponseEntity.ok(donneurService.demandesUrgentes(principal.getUtilisateur()));
    }

    @PostMapping("/rendez-vous")
    public ResponseEntity<RendezVousResponse> prendreRendezVous(@AuthenticationPrincipal UtilisateurPrincipal principal,
                                                                  @Valid @RequestBody RendezVousRequest req) {
        return ResponseEntity.ok(donneurService.prendreRendezVous(principal.getUtilisateur(), req));
    }

    @DeleteMapping("/rendez-vous/{id}")
    public ResponseEntity<Void> annulerRendezVous(@AuthenticationPrincipal UtilisateurPrincipal principal,
                                                    @PathVariable Long id) {
        donneurService.annulerRendezVous(principal.getUtilisateur(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/dons")
    public ResponseEntity<List<DonResponse>> dons(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return ResponseEntity.ok(donneurService.historiqueDons(principal.getUtilisateur()));
    }

    @GetMapping("/rendez-vous")
    public ResponseEntity<List<RendezVousResponse>> rendezVous(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return ResponseEntity.ok(donneurService.rendezVous(principal.getUtilisateur()));
    }

    @GetMapping("/etablissements")
    public ResponseEntity<List<EtablissementResponse>> etablissements(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return ResponseEntity.ok(donneurService.etablissements(principal.getUtilisateur()));
    }

    @GetMapping("/etablissements/{id}/creneaux")
    public ResponseEntity<List<CreneauResponse>> creneaux(@PathVariable Long id,
                                                            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(donneurService.creneaux(id, date));
    }
}
