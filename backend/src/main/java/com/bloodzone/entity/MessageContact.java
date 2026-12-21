package com.bloodzone.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Message laissé depuis la page Contact, lu par les coordinateurs. */
@Entity
@Table(name = "messages_contact")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageContact {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(nullable = false, length = 120)
    private String sujet;

    @Column(nullable = false, length = 3000)
    private String message;

    @Column(name = "date_envoi", nullable = false)
    private LocalDateTime dateEnvoi;

    @Column(nullable = false)
    private boolean traite;
}
