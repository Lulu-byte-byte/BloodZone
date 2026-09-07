package com.bloodzone.service;

import com.bloodzone.entity.Notification;
import com.bloodzone.entity.Utilisateur;
import com.bloodzone.entity.enums.TypeNotification;
import com.bloodzone.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public void creer(Utilisateur utilisateur, String message, TypeNotification type) {
        notificationRepository.save(Notification.builder()
                .utilisateur(utilisateur)
                .message(message)
                .type(type)
                .lue(false)
                .dateEnvoi(LocalDateTime.now())
                .build());
    }
}
