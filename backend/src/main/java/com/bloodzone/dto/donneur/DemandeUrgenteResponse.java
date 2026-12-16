package com.bloodzone.dto.donneur;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DemandeUrgenteResponse {
    private Long id;
    private String groupeSanguinRecherche;
    private List<String> groupesCompatibles;
    private Integer quantiteNecessaire;
    /** Donneurs avec un rendez-vous à venir. */
    private int donneursAttendus;
    /** Poches déjà prélevées et non écartées par les analyses. */
    private int pochesRecueillies;
    private int donneursManquants;
    private String niveauUrgence;
    private String description;
    private LocalDateTime dateCreation;
    private LocalDateTime dateLimite;
    private LocalDateTime dateCloture;
    private String motifCloture;
    private String statut;
    private String codePartage;
    private String nomEtablissement;
    private String villeEtablissement;
    private String adresseEtablissement;
    private String telephoneEtablissement;
    private Long profilEtablissementId;
}
