package com.bloodzone.entity;

import com.bloodzone.entity.enums.StatutValidation;
import com.bloodzone.entity.enums.TypeEtablissement;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "profils_etablissements")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfilEtablissement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false, unique = true)
    private Utilisateur utilisateur;

    @Column(name = "nom_etablissement", nullable = false)
    private String nomEtablissement;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_etablissement", nullable = false)
    private TypeEtablissement typeEtablissement;

    private String ville;

    private String adresse;

    private String telephone;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_validation", nullable = false)
    @Builder.Default
    private StatutValidation statutValidation = StatutValidation.EN_ATTENTE;

    @OneToMany(mappedBy = "profilEtablissement", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<StockSang> stocks = new ArrayList<>();

    @OneToMany(mappedBy = "profilEtablissement", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<DemandeUrgente> demandesUrgentes = new ArrayList<>();

    @OneToMany(mappedBy = "profilEtablissement", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RendezVousDon> rendezVous = new ArrayList<>();

    @OneToMany(mappedBy = "profilEtablissement", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Don> dons = new ArrayList<>();
}
