package com.bloodzone.service;

import com.bloodzone.dto.auth.MessageResponse;
import com.bloodzone.dto.compte.MessageContactRequest;
import com.bloodzone.dto.compte.MessageContactResponse;
import com.bloodzone.entity.MessageContact;
import com.bloodzone.entity.Utilisateur;
import com.bloodzone.entity.enums.Role;
import com.bloodzone.entity.enums.TypeNotification;
import com.bloodzone.exception.RessourceNonTrouveeException;
import com.bloodzone.exception.TropDeTentativesException;
import com.bloodzone.repository.MessageContactRepository;
import com.bloodzone.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Page Contact : les messages sont gardés en base et signalés aux coordinateurs. */
@Service
@RequiredArgsConstructor
public class ContactService {

    static final int MESSAGES_PAR_HEURE = 5;
    private static final MessageResponse MERCI = new MessageResponse("Merci, votre message a bien été envoyé. Nous vous répondrons par email.");

    private final MessageContactRepository messageContactRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final NotificationService notificationService;
    private final Clock horloge;
    private final Map<String, Deque<Instant>> envoisParAdresse = new ConcurrentHashMap<>();

    @Transactional
    public MessageResponse envoyer(MessageContactRequest req, String adresse) {
        limiter(adresse);
        // Un robot remplit le champ caché : on fait comme si tout allait bien, sans rien garder
        if (req.getSite() != null && !req.getSite().isBlank()) return MERCI;
        MessageContact message = messageContactRepository.save(MessageContact.builder()
                .nom(req.getNom().trim())
                .email(req.getEmail().trim())
                .sujet(req.getSujet().trim())
                .message(req.getMessage().trim())
                .dateEnvoi(LocalDateTime.now(horloge))
                .traite(false)
                .build());
        utilisateurRepository.findByRole(Role.COORDINATEUR).stream()
                .filter(Utilisateur::peutSeConnecter)
                .forEach(c -> notificationService.creer(c, "Nouveau message de contact : « " + message.getSujet() + " »",
                        TypeNotification.INFO, "/coordinateur/messages"));
        return MERCI;
    }

    @Transactional(readOnly = true)
    public List<MessageContactResponse> lister() {
        return messageContactRepository.findTop200ByOrderByDateEnvoiDesc().stream().map(m -> MessageContactResponse.builder()
                .id(m.getId()).nom(m.getNom()).email(m.getEmail()).sujet(m.getSujet()).message(m.getMessage())
                .dateEnvoi(m.getDateEnvoi()).traite(m.isTraite()).build()).toList();
    }

    @Transactional
    public void marquerTraite(Long id) {
        MessageContact message = messageContactRepository.findById(id)
                .orElseThrow(() -> new RessourceNonTrouveeException("Message introuvable"));
        message.setTraite(true);
        messageContactRepository.save(message);
    }

    private void limiter(String adresse) {
        Instant maintenant = horloge.instant();
        Deque<Instant> envois = envoisParAdresse.computeIfAbsent(adresse, a -> new ArrayDeque<>());
        synchronized (envois) {
            while (!envois.isEmpty() && envois.peekFirst().isBefore(maintenant.minus(Duration.ofHours(1)))) envois.pollFirst();
            if (envois.size() >= MESSAGES_PAR_HEURE) {
                throw new TropDeTentativesException("Vous avez envoyé plusieurs messages. Réessayez dans une heure.");
            }
            envois.addLast(maintenant);
        }
    }
}
