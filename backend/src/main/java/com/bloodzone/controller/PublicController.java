package com.bloodzone.controller;

import com.bloodzone.dto.commun.ActivitePubliqueResponse;
import com.bloodzone.dto.commun.DemandePubliqueResponse;
import com.bloodzone.dto.commun.StatistiquesPubliquesResponse;
import com.bloodzone.service.PublicService;
import com.bloodzone.service.ContactService;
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

    @GetMapping("/statistiques")
    public ResponseEntity<StatistiquesPubliquesResponse> statistiques() {
        return ResponseEntity.ok(publicService.statistiques());
    }
}
