package com.bloodzone.service;

import com.bloodzone.entity.HistoriqueEmail;
import com.bloodzone.entity.enums.StatutEmail;
import com.bloodzone.entity.enums.TypeEmail;
import com.bloodzone.repository.HistoriqueEmailRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Trois modes d'envoi :
 * - brevo : API HTTPS, seul mode qui fonctionne sur l'offre gratuite de Render (ports SMTP bloqués) ;
 * - smtp : serveur classique ;
 * - journal : rien n'est envoyé, le code apparaît dans la console (développement).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm");
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    private final JavaMailSender javaMailSender;
    private final TemplateEngine templateEngine;
    private final HistoriqueEmailRepository historiqueEmailRepository;
    private final ObjectMapper objectMapper;
    private final Clock horloge;

    @Value("${app.email.mode}")
    private String mode;
    @Value("${app.email.expediteur:}")
    private String expediteur;
    @Value("${app.email.brevo-cle:}")
    private String cleBrevo;
    @Value("${app.email.brevo-url:https://api.brevo.com/v3/smtp/email}")
    private String urlBrevo;
    @Value("${app.frontend.url}")
    private String frontendUrl;

    public void envoyerCode(String destinataire, String nom, String code, LocalDateTime expiration, TypeEmail type) {
        Context contexte = new Context();
        contexte.setVariable("nom", nom);
        contexte.setVariable("code", code);
        contexte.setVariable("expiration", expiration.format(FORMAT));
        contexte.setVariable("intro", switch (type) {
            case ACTIVATION -> "Voici le code pour activer votre compte BloodZone :";
            case CONNEXION -> "Voici le code pour terminer votre connexion :";
            default -> "Voici le code pour choisir un nouveau mot de passe :";
        });
        if ("journal".equals(mode)) log.info("Code {} pour {} : {}", type, destinataire, code);
        envoyer(destinataire, switch (type) {
                    case ACTIVATION -> "Votre code d'activation BloodZone";
                    case CONNEXION -> "Votre code de connexion BloodZone";
                    default -> "Votre nouveau mot de passe BloodZone";
                },
                templateEngine.process("email-code", contexte), type);
    }

    public void envoyerMessage(String destinataire, String nom, String sujet, String message,
                               String bouton, String lien, TypeEmail type) {
        Context contexte = new Context();
        contexte.setVariable("nom", nom);
        contexte.setVariable("message", message);
        contexte.setVariable("bouton", bouton);
        contexte.setVariable("lien", frontendUrl + lien);
        contexte.setVariable("preferences", frontendUrl + "/profil");
        envoyer(destinataire, sujet, templateEngine.process("email-message", contexte), type);
    }

    private void envoyer(String destinataire, String sujet, String contenu, TypeEmail type) {
        StatutEmail statut = StatutEmail.REUSSI;
        try {
            switch (mode) {
                case "brevo" -> parBrevo(destinataire, sujet, contenu);
                case "smtp" -> parSmtp(destinataire, sujet, contenu);
                default -> log.info("Email « {} » non envoyé (mode journal)", sujet);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            statut = StatutEmail.ECHEC;
        } catch (Exception e) {
            statut = StatutEmail.ECHEC;
            log.error("Échec d'envoi de l'email « {} » : {}", sujet, e.getMessage());
        }
        historiqueEmailRepository.save(HistoriqueEmail.builder()
                .destinataire(destinataire)
                .sujet(sujet)
                // Le code ne doit pas rester lisible en base
                .contenu(type == TypeEmail.DEMANDE_URGENTE ? contenu : sujet)
                .type(type)
                .statut(statut)
                .dateEnvoi(LocalDateTime.now(horloge))
                .build());
    }

    private void parSmtp(String destinataire, String sujet, String contenu) throws Exception {
        MimeMessage message = javaMailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");
        if (!expediteur.isBlank()) helper.setFrom(expediteur);
        helper.setTo(destinataire);
        helper.setSubject(sujet);
        helper.setText(contenu, true);
        javaMailSender.send(message);
    }

    private void parBrevo(String destinataire, String sujet, String contenu) throws IOException, InterruptedException {
        String corps = objectMapper.writeValueAsString(Map.of(
                "sender", Map.of("name", "BloodZone", "email", expediteur),
                "to", List.of(Map.of("email", destinataire)),
                "subject", sujet,
                "htmlContent", contenu));
        HttpRequest requete = HttpRequest.newBuilder(URI.create(urlBrevo))
                .timeout(Duration.ofSeconds(15))
                .header("api-key", cleBrevo)
                .header("content-type", "application/json")
                .header("accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(corps))
                .build();
        HttpResponse<String> reponse = HTTP.send(requete, HttpResponse.BodyHandlers.ofString());
        if (reponse.statusCode() >= 300) throw new IOException("Brevo a répondu " + reponse.statusCode() + " " + reponse.body());
    }
}
