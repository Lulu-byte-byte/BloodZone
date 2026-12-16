package com.bloodzone.repository;

import com.bloodzone.entity.Notification;
import com.bloodzone.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findTop50ByUtilisateurOrderByDateEnvoiDesc(Utilisateur utilisateur);
    List<Notification> findByUtilisateurAndLueFalse(Utilisateur utilisateur);
    long countByUtilisateurAndLueFalse(Utilisateur utilisateur);
}
