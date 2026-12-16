package com.bloodzone.entity;

import com.bloodzone.entity.enums.ActionSecurite;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/** Trace des actions sensibles. Aucun mot de passe, code ni donnée de santé. */
@Entity
@Table(name = "journal_securite")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EvenementSecurite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "date_action", nullable = false)
    private LocalDateTime dateAction;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActionSecurite action;

    /** Email de la personne à l'origine de l'action. */
    @Column(nullable = false)
    private String auteur;

    /** Compte ou établissement concerné, s'il est différent. */
    private String cible;
}
