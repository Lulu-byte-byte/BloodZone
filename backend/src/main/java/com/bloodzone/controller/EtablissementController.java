package com.bloodzone.controller;

import com.bloodzone.dto.donneur.DemandeUrgenteResponse;
import com.bloodzone.dto.donneur.DonResponse;
import com.bloodzone.dto.donneur.RendezVousResponse;
import com.bloodzone.dto.etablissement.*;
import com.bloodzone.security.UtilisateurPrincipal;
import com.bloodzone.service.EtablissementService;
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
