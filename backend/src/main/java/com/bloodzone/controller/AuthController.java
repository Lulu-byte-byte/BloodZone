package com.bloodzone.controller;

import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;
import com.bloodzone.dto.auth.*;
import com.bloodzone.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentification et compte")
public class AuthController {

    private final AuthService authService;

    @PostMapping(value = "/inscription", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MessageResponse> inscription(@Valid @RequestBody InscriptionRequest req) {
        return ResponseEntity.ok(authService.inscrire(req));
    }

    /** Inscription d'un établissement, avec la copie de son acte d'autorisation. */
    @PostMapping(value = "/inscription", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<MessageResponse> inscriptionAvecPiece(@Valid @RequestPart("donnees") InscriptionRequest req,
                                                                @RequestPart("piece") MultipartFile piece) throws IOException {
        return ResponseEntity.ok(authService.inscrire(req, piece.getBytes()));
    }

    @PostMapping("/verification-code")
    public ResponseEntity<MessageResponse> verificationCode(@Valid @RequestBody VerificationCodeRequest req) {
        return ResponseEntity.ok(authService.verifierCode(req));
    }

    @PostMapping("/renvoi-code")
    public ResponseEntity<MessageResponse> renvoiCode(@Valid @RequestBody RenvoiCodeRequest req) {
        return ResponseEntity.ok(authService.renvoyerCode(req));
    }

    @PostMapping("/connexion")
    public ResponseEntity<AuthResponse> connexion(@Valid @RequestBody ConnexionRequest req, HttpServletRequest requete) {
        return ResponseEntity.ok(authService.connecter(req, requete.getRemoteAddr()));
    }

    @PostMapping("/deconnexion")
    public ResponseEntity<MessageResponse> deconnexion() {
        // Authentification sans état (JWT) : la déconnexion est gérée côté client
        // en supprimant le jeton stocké. Cet endpoint confirme l'action.
        return ResponseEntity.ok(new MessageResponse("Déconnexion effectuée avec succès"));
    }

    @PostMapping("/mot-de-passe-oublie")
    public ResponseEntity<MessageResponse> motDePasseOublie(@Valid @RequestBody RenvoiCodeRequest req) {
        return ResponseEntity.ok(authService.demanderNouveauMotDePasse(req));
    }

    @PostMapping("/reinitialisation")
    public ResponseEntity<MessageResponse> reinitialisation(@Valid @RequestBody ReinitialisationRequest req) {
        return ResponseEntity.ok(authService.reinitialiser(req));
    }
}
