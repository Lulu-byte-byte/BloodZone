package com.bloodzone.dto.commun;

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
public class DemandePubliqueResponse {
    private Long id;
    private Long etablissementId;
    private String code;
    private String groupeSanguinRecherche;
    private List<String> groupesCompatibles;
    private int quantiteNecessaire;
    private int donneursAttendus;
    private int pochesRecueillies;
    private int donneursManquants;
    private String niveauUrgence;
    private boolean ouverte;
    private LocalDateTime dateCreation;
    private LocalDateTime dateLimite;
    private String nomEtablissement;
    private String villeEtablissement;
    private String adresseEtablissement;
    private String telephoneEtablissement;
    private String repereEtablissement;
    private String horairesEtablissement;
    /** Change à chaque nouvelle photo de l'établissement ; nul si aucune. */
    private LocalDateTime photoEtablissement;
    private boolean autorisationVerifiee;
}
