package com.bloodzone.entity;

import com.bloodzone.entity.enums.GroupeSanguin;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "profils_donneurs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfilDonneur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false, unique = true)
    private Utilisateur utilisateur;

    @Enumerated(EnumType.STRING)
    @Column(name = "groupe_sanguin")
    private GroupeSanguin groupeSanguin;

    /** Vrai quand une banque de sang a testé le groupe ; sinon il est seulement déclaré. */
    @Column(name = "groupe_verifie")
    private Boolean groupeVerifie;

    /** Alertes par email en cas d'urgence élevée, actives par défaut. */
    @Column(name = "alertes_email")
    private Boolean alertesEmail;

    @Column(name = "date_naissance")
    private LocalDate dateNaissance;

    private String ville;

    private String telephone;

    @Column(name = "date_dernier_don")
    private LocalDate dateDernierDon;

    @OneToMany(mappedBy = "profilDonneur", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RendezVousDon> rendezVous = new ArrayList<>();

    @OneToMany(mappedBy = "profilDonneur", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Don> dons = new ArrayList<>();

    public boolean aGroupeVerifie() {
        return groupeSanguin != null && Boolean.TRUE.equals(groupeVerifie);
    }

    public boolean accepteAlertesEmail() {
        return !Boolean.FALSE.equals(alertesEmail);
    }
}
