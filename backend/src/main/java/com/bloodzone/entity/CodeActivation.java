package com.bloodzone.entity;

import com.bloodzone.entity.enums.ObjetCode;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "codes_activation")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CodeActivation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 6)
    private String code;

    @Column(name = "date_generation", nullable = false)
    private LocalDateTime dateGeneration;

    @Column(name = "date_expiration", nullable = false)
    private LocalDateTime dateExpiration;

    @Column(nullable = false)
    @Builder.Default
    private boolean utilise = false;

    @Column(name = "tentatives")
    private Integer tentatives;

    /** Absent sur les anciens codes, qui servaient tous à l'activation. */
    @Enumerated(EnumType.STRING)
    @Column(name = "objet")
    private ObjetCode objet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;
}
