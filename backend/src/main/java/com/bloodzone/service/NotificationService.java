package com.bloodzone.service;

import com.bloodzone.dto.commun.NotificationResponse;
import com.bloodzone.entity.Notification;
import com.bloodzone.entity.Utilisateur;
import com.bloodzone.entity.enums.TypeNotification;
import com.bloodzone.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final Clock horloge;

    public void creer(Utilisateur utilisateur, String message, TypeNotification type) {
        creer(utilisateur, message, type, null);
    }

    public void creer(Utilisateur utilisateur, String message, TypeNotification type, String lien) {
        notificationRepository.save(Notification.builder()
                .utilisateur(utilisateur)
                .message(message)
                .type(type)
                .lien(lien)
                .lue(false)
                .dateEnvoi(LocalDateTime.now(horloge))
                .build());
    }

    public List<NotificationResponse> lister(Utilisateur utilisateur) {
        return notificationRepository.findTop50ByUtilisateurOrderByDateEnvoiDesc(utilisateur).stream()
                .map(n -> NotificationResponse.builder()
                        .id(n.getId())
                        .message(n.getMessage())
                        .type(n.getType().name())
                        .lien(n.getLien())
                        .lue(n.isLue())
                        .dateEnvoi(n.getDateEnvoi())
                        .build())
                .toList();
    }

    public long compterNonLues(Utilisateur utilisateur) {
        return notificationRepository.countByUtilisateurAndLueFalse(utilisateur);
    }

    @Transactional
    public void toutMarquerLu(Utilisateur utilisateur) {
        List<Notification> nonLues = notificationRepository.findByUtilisateurAndLueFalse(utilisateur);
        nonLues.forEach(n -> n.setLue(true));
        notificationRepository.saveAll(nonLues);
    }
}
