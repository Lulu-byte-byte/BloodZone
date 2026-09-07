package com.bloodzone.service;

import com.bloodzone.entity.HistoriqueEmail;
import com.bloodzone.entity.enums.StatutEmail;
import com.bloodzone.entity.enums.TypeEmail;
import com.bloodzone.repository.HistoriqueEmailRepository;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender javaMailSender;
    private final TemplateEngine templateEngine;
    private final HistoriqueEmailRepository historiqueEmailRepository;

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm");

    public void envoyerCodeActivation(String destinataire, String nom, String code, LocalDateTime expiration) {
        String sujet = "Votre code d'activation BloodZone";
        Context context = new Context();
        context.setVariable("nom", nom);
        context.setVariable("code", code);
        context.setVariable("expiration", expiration.format(FORMAT));
        String contenu = templateEngine.process("email-activation", context);

        StatutEmail statut = StatutEmail.REUSSI;
        try {
            MimeMessage message = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
            helper.setTo(destinataire);
            helper.setSubject(sujet);
            helper.setText(contenu, true);
            javaMailSender.send(message);
        } catch (Exception e) {
            statut = StatutEmail.ECHEC;
            log.warn("Envoi d'email impossible (probablement en environnement local sans SMTP configuré) : {}", e.getMessage());
        }

        historiqueEmailRepository.save(HistoriqueEmail.builder()
                .destinataire(destinataire)
                .sujet(sujet)
                .contenu(contenu)
                .type(TypeEmail.ACTIVATION)
                .statut(statut)
                .dateEnvoi(LocalDateTime.now())
                .build());
    }
}
