package com.bloodzone.entity;

import com.bloodzone.entity.enums.StatutRendezVous;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "rendez_vous_dons")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RendezVousDon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profil_donneur_id", nullable = false)
    private ProfilDonneur profilDonneur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profil_etablissement_id", nullable = false)
    private ProfilEtablissement profilEtablissement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "demande_urgente_id")
    private DemandeUrgente demandeUrgente;

    @Column(name = "date_rendez_vous", nullable = false)
    private LocalDate dateRendezVous;

    @Column(name = "creneau_horaire", nullable = false)
    private String creneauHoraire;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatutRendezVous statut = StatutRendezVous.PLANIFIE;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation;

    /** Vrai si le donneur est arrivé par le lien partagé. */
    @Column(name = "via_partage")
    private Boolean viaPartage;

    @OneToOne(mappedBy = "rendezVous", cascade = CascadeType.ALL, orphanRemoval = true)
    private Don don;
}
