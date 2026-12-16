package com.bloodzone.entity;

import com.bloodzone.entity.enums.MethodeConnexion;
import com.bloodzone.entity.enums.Role;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "utilisateurs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "mot_de_passe")
    private String motDePasse;

    @Enumerated(EnumType.STRING)
    @Column(name = "methode_connexion", nullable = false)
    private MethodeConnexion methodeConnexion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name = "compte_actif", nullable = false)
    @Builder.Default
    private boolean compteActif = false;

    /** Suspendu par un coordinateur : seul un coordinateur peut lever la suspension. */
    @Column(name = "suspendu")
    private Boolean suspendu;

    /** Augmenter ce nombre rend inutilisables tous les jetons déjà émis. */
    @Column(name = "version_sessions")
    private Integer versionSessions;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "derniere_connexion")
    private LocalDateTime derniereConnexion;

    @OneToOne(mappedBy = "utilisateur", cascade = CascadeType.ALL, orphanRemoval = true)
    private ProfilDonneur profilDonneur;

    @OneToOne(mappedBy = "utilisateur", cascade = CascadeType.ALL, orphanRemoval = true)
    private ProfilEtablissement profilEtablissement;

    @OneToMany(mappedBy = "utilisateur", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CodeActivation> codesActivation = new ArrayList<>();

    @OneToMany(mappedBy = "utilisateur", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Notification> notifications = new ArrayList<>();

    public boolean estSuspendu() {
        return Boolean.TRUE.equals(suspendu);
    }

    public int versionDesSessions() {
        return versionSessions == null ? 0 : versionSessions;
    }

    public void revoquerSessions() {
        versionSessions = versionDesSessions() + 1;
    }

    public boolean peutSeConnecter() {
        return compteActif && !estSuspendu();
    }
}
