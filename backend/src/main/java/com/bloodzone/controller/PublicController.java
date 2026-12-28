package com.bloodzone.controller;

import com.bloodzone.dto.commun.ActivitePubliqueResponse;
import com.bloodzone.dto.commun.DemandePubliqueResponse;
import com.bloodzone.dto.commun.StatistiquesPubliquesResponse;
import com.bloodzone.service.PublicService;
import com.bloodzone.service.ContactService;
import com.bloodzone.service.PhotoEtablissementService;
import com.bloodzone.dto.commun.EtablissementPublicResponse;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import java.time.Duration;
import com.bloodzone.dto.auth.MessageResponse;
import com.bloodzone.dto.compte.MessageContactRequest;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/public")
@RequiredArgsConstructor
@Tag(name = "Public")
public class PublicController {

    private final PublicService publicService;
    private final ContactService contactService;
    private final PhotoEtablissementService photoEtablissementService;

    @GetMapping("/demandes/{code}")
    public ResponseEntity<DemandePubliqueResponse> demande(@PathVariable String code) {
        return ResponseEntity.ok(publicService.demande(code));
    }

    @GetMapping("/demandes")
    public ResponseEntity<List<DemandePubliqueResponse>> demandesOuvertes() {
        return ResponseEntity.ok(publicService.demandesOuvertes());
    }

    @PostMapping("/contact")
    public ResponseEntity<MessageResponse> contact(@Valid @RequestBody MessageContactRequest req, HttpServletRequest requete) {
        return ResponseEntity.ok(contactService.envoyer(req, requete.getRemoteAddr()));
    }

    @GetMapping("/activite")
    public ResponseEntity<List<ActivitePubliqueResponse>> activite() {
        return ResponseEntity.ok(publicService.activite());
    }

    @GetMapping("/etablissements")
    public ResponseEntity<List<EtablissementPublicResponse>> etablissements() {
        return ResponseEntity.ok(publicService.etablissements());
    }

    /** L'URL change avec la photo (paramètre v) : elle peut donc être gardée en cache longtemps. */
    @GetMapping(value = "/etablissements/{id}/photo", produces = MediaType.IMAGE_JPEG_VALUE)
    public ResponseEntity<byte[]> photoEtablissement(@PathVariable Long id) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic())
                .body(photoEtablissementService.lirePublique(id));
    }

    @GetMapping("/statistiques")
    public ResponseEntity<StatistiquesPubliquesResponse> statistiques() {
        return ResponseEntity.ok(publicService.statistiques());
    }
}
