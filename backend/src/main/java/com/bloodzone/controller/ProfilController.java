package com.bloodzone.controller;

import com.bloodzone.dto.commun.ProfilResponse;
import com.bloodzone.dto.commun.ProfilUpdateRequest;
import com.bloodzone.security.UtilisateurPrincipal;
import com.bloodzone.service.ProfilService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profil")
@RequiredArgsConstructor
@Tag(name = "Profil")
public class ProfilController {

    private final ProfilService profilService;

    @GetMapping
    public ResponseEntity<ProfilResponse> consulter(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return ResponseEntity.ok(profilService.consulter(principal.getUtilisateur()));
    }

    @PutMapping
    public ResponseEntity<ProfilResponse> mettreAJour(@AuthenticationPrincipal UtilisateurPrincipal principal,
                                                        @RequestBody ProfilUpdateRequest req) {
        return ResponseEntity.ok(profilService.mettreAJour(principal.getUtilisateur(), req));
    }
}
