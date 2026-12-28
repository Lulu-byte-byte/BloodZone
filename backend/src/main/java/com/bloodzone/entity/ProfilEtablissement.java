package com.bloodzone.entity;

import com.bloodzone.entity.enums.StatutJuridique;
import com.bloodzone.entity.enums.StatutValidation;
import com.bloodzone.entity.enums.TypeEtablissement;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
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

    /** Point de repère pour trouver l'entrée, affiché aux donneurs. */
    @Column(length = 300)
    private String repere;

    /** Jours et heures où les donneurs sont reçus. */
    @Column(length = 300)
    private String horaires;

    // ------------------------------------------------ Autorisation du ministère de la Santé publique

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_juridique")
    private StatutJuridique statutJuridique;

    @Column(name = "numero_autorisation", length = 120)
    private String numeroAutorisation;

    @Column(name = "date_autorisation")
    private LocalDate dateAutorisation;

    /** Catégorie inscrite sur l'acte : hôpital, clinique, centre de santé... */
    @Column(name = "categorie_autorisation", length = 120)
    private String categorieAutorisation;

    /** Date à laquelle le responsable a certifié l'authenticité du document. */
    @Column(name = "date_declaration")
    private LocalDateTime dateDeclaration;

    /** Vrai seulement quand un coordinateur a contrôlé la pièce point par point. */
    @Column(name = "autorisation_verifiee")
    private Boolean autorisationVerifiee;

    @Column(name = "date_verification_autorisation")
    private LocalDateTime dateVerificationAutorisation;

    /** Le coordinateur attend une autre pièce : l'établissement peut se connecter pour l'envoyer. */
    @Column(name = "piece_demandee")
    private Boolean pieceDemandee;

    @Column(name = "message_coordinateur", length = 1000)
    private String messageCoordinateur;

    /** Pour les établissements validés avant l'obligation : date après laquelle ils ne peuvent plus publier sans pièce. */
    @Column(name = "date_limite_autorisation")
    private LocalDateTime dateLimiteAutorisation;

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

    public boolean aAutorisationVerifiee() {
        return Boolean.TRUE.equals(autorisationVerifiee);
    }

    public boolean attendAutrePiece() {
        return Boolean.TRUE.equals(pieceDemandee);
    }
}
