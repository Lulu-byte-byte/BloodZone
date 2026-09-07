package com.bloodzone.entity;

import com.bloodzone.entity.enums.StatutEmail;
import com.bloodzone.entity.enums.TypeEmail;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "historique_emails")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class HistoriqueEmail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String destinataire;

    @Column(nullable = false)
    private String sujet;

    @Lob
    @Column(nullable = false)
    private String contenu;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeEmail type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutEmail statut;

    @Column(name = "date_envoi", nullable = false)
    private LocalDateTime dateEnvoi;
}
