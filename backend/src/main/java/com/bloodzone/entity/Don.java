package com.bloodzone.entity;

import com.bloodzone.entity.enums.GroupeSanguin;
import com.bloodzone.entity.enums.StatutValidationDon;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "dons")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Don {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rendez_vous_id", unique = true)
    private RendezVousDon rendezVous;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profil_donneur_id", nullable = false)
    private ProfilDonneur profilDonneur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profil_etablissement_id", nullable = false)
    private ProfilEtablissement profilEtablissement;

    @Column(name = "date_don", nullable = false)
    private LocalDate dateDon;

    @Column(name = "quantite_ml", nullable = false)
    private Integer quantiteMl;

    @Enumerated(EnumType.STRING)
    @Column(name = "groupe_sanguin", nullable = false)
    private GroupeSanguin groupeSanguin;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_validation", nullable = false)
    @Builder.Default
    private StatutValidationDon statutValidation = StatutValidationDon.EN_ANALYSE;

    @Column(name = "date_analyse")
    private LocalDate dateAnalyse;
}
