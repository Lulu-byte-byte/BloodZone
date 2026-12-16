package com.bloodzone.controller;

import com.bloodzone.dto.commun.NotificationResponse;
import com.bloodzone.security.UtilisateurPrincipal;
import com.bloodzone.service.NotificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications")
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> lister(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return ResponseEntity.ok(notificationService.lister(principal.getUtilisateur()));
    }

    @GetMapping("/non-lues")
    public ResponseEntity<Map<String, Long>> nonLues(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        return ResponseEntity.ok(Map.of("total", notificationService.compterNonLues(principal.getUtilisateur())));
    }

    @PutMapping("/lues")
    public ResponseEntity<Void> toutMarquerLu(@AuthenticationPrincipal UtilisateurPrincipal principal) {
        notificationService.toutMarquerLu(principal.getUtilisateur());
        return ResponseEntity.noContent().build();
    }
}
