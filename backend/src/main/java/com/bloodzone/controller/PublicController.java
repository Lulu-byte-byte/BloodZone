package com.bloodzone.controller;

import com.bloodzone.dto.commun.DemandePubliqueResponse;
import com.bloodzone.dto.commun.StatistiquesPubliquesResponse;
import com.bloodzone.service.PublicService;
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

    @GetMapping("/demandes/{code}")
    public ResponseEntity<DemandePubliqueResponse> demande(@PathVariable String code) {
        return ResponseEntity.ok(publicService.demande(code));
    }

    @GetMapping("/statistiques")
    public ResponseEntity<StatistiquesPubliquesResponse> statistiques() {
        return ResponseEntity.ok(publicService.statistiques());
    }
}
