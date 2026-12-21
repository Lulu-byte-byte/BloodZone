package com.bloodzone.controller;

import com.bloodzone.dto.auth.MessageResponse;
import com.bloodzone.service.AuthService;
import com.bloodzone.service.CompteService;
import com.bloodzone.dto.compte.SuppressionCompteRequest;
import com.bloodzone.service.PhotoService;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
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
    private final PhotoService photoService;
    private final AuthService authService;
    private final CompteService compteService;

    @GetMapping
    public ResponseEntity<ProfilResponse> consulter(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return ResponseEntity.ok(profilService.consulter(principal.getUtilisateur()));
    }

    @PutMapping
    public ResponseEntity<ProfilResponse> mettreAJour(@AuthenticationPrincipal UtilisateurPrincipal principal,
                                                        @RequestBody ProfilUpdateRequest req) {
        return ResponseEntity.ok(profilService.mettreAJour(principal.getUtilisateur(), req));
    }

    @GetMapping(value = "/photo", produces = MediaType.IMAGE_JPEG_VALUE)
    public ResponseEntity<byte[]> photo(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(photoService.lire(principal.getUtilisateur()));
    }

    @PutMapping(value = "/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProfilResponse> changerPhoto(@AuthenticationPrincipal UtilisateurPrincipal principal,
                                                         @RequestParam("photo") MultipartFile photo) throws IOException {
        photoService.enregistrer(principal.getUtilisateur(), photo.getBytes());
        return ResponseEntity.ok(profilService.consulter(principal.getUtilisateur()));
    }

    @DeleteMapping("/photo")
    public ResponseEntity<ProfilResponse> supprimerPhoto(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        photoService.supprimer(principal.getUtilisateur());
        return ResponseEntity.ok(profilService.consulter(principal.getUtilisateur()));
    }

    @PostMapping("/suppression")
    public ResponseEntity<MessageResponse> supprimerCompte(@AuthenticationPrincipal UtilisateurPrincipal principal,
                                                           @RequestBody SuppressionCompteRequest req) {
        return ResponseEntity.ok(compteService.supprimer(principal.getUtilisateur(), req));
    }

    @PostMapping("/deconnexion-partout")
    public ResponseEntity<MessageResponse> deconnexionPartout(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return ResponseEntity.ok(authService.deconnecterPartout(principal.getUtilisateur()));
    }
}
