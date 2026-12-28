package com.bloodzone.config;

import com.bloodzone.service.AutorisationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/** Une seule fois par établissement : ceux validés avant l'obligation reçoivent 30 jours pour envoyer leur autorisation. */
@Component
@RequiredArgsConstructor
@Slf4j
public class DelaiAutorisationInitializer {

    private final AutorisationService autorisationService;

    @EventListener(ApplicationReadyEvent.class)
    public void accorderDelai() {
        int nombre = autorisationService.accorderDelaiAuxExistants();
        if (nombre > 0) log.info("{} établissement(s) ont reçu un délai pour envoyer leur autorisation", nombre);
    }
}
