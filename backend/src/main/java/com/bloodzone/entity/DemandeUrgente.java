package com.bloodzone.entity;

import com.bloodzone.entity.enums.GroupeSanguin;
import com.bloodzone.entity.enums.MotifCloture;
import com.bloodzone.entity.enums.NiveauUrgence;
import com.bloodzone.entity.enums.StatutDemande;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "demandes_urgentes")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DemandeUrgente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profil_etablissement_id", nullable = false)
    private ProfilEtablissement profilEtablissement;

    @Enumerated(EnumType.STRING)
    @Column(name = "groupe_sanguin_recherche", nullable = false)
    private GroupeSanguin groupeSanguinRecherche;

    @Column(name = "quantite_necessaire", nullable = false)
    private Integer quantiteNecessaire;

    @Enumerated(EnumType.STRING)
    @Column(name = "niveau_urgence", nullable = false)
    private NiveauUrgence niveauUrgence;

    @Column(length = 2000)
    private String description;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_limite", nullable = false)
    private LocalDateTime dateLimite;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatutDemande statut = StatutDemande.OUVERTE;

    /** Code aléatoire du lien public partagé par la famille. */
    @Column(name = "code_partage", unique = true, length = 16)
    private String codePartage;

    @Column(name = "date_cloture")
    private LocalDateTime dateCloture;

    @Enumerated(EnumType.STRING)
    @Column(name = "motif_cloture")
    private MotifCloture motifCloture;

    @OneToMany(mappedBy = "demandeUrgente", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RendezVousDon> rendezVous = new ArrayList<>();
}
