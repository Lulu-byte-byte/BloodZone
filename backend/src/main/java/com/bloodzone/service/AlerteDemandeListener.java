package com.bloodzone.service;

import com.bloodzone.entity.enums.TypeEmail;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class AlerteDemandeListener {

    private final EmailService emailService;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void envoyer(AlerteDemande alerte) {
        alerte.destinataires().forEach(d -> emailService.envoyerMessage(d.email(), d.nom(),
                "Un patient a besoin de votre groupe sanguin", alerte.message(),
                "Je peux donner", alerte.lien(), TypeEmail.DEMANDE_URGENTE));
    }
}
