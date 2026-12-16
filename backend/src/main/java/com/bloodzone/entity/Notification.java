package com.bloodzone.entity;

import com.bloodzone.entity.enums.TypeNotification;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @Column(nullable = false, length = 1000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeNotification type;

    /** Page de l'application à ouvrir, par exemple /donneur/rendez-vous. */
    @Column(name = "lien")
    private String lien;

    @Column(nullable = false)
    @Builder.Default
    private boolean lue = false;

    @Column(name = "date_envoi", nullable = false)
    private LocalDateTime dateEnvoi;
}
