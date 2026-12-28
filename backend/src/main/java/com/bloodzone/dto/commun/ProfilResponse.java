package com.bloodzone.dto.commun;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfilResponse {
    private Long id;
    private String nom;
    private String email;
    private String role;
    private String methodeConnexion;
    private LocalDateTime dateCreation;
    private LocalDateTime derniereConnexion;
    /** Change à chaque nouvelle photo ; nul si aucune photo. */
    private LocalDateTime photoMiseAJour;

    // champs donneur
    private String groupeSanguin;
    private boolean groupeVerifie;
    private boolean alertesEmail;
    private LocalDate dateNaissance;
    private String ville;
    private String telephone;
    private LocalDate dateDernierDon;

    // champs etablissement
    private String nomEtablissement;
    private String typeEtablissement;
    private String adresse;
    private String statutValidation;
    private String repere;
    private String horaires;
    /** Change à chaque nouvelle photo de la façade ; nul si aucune. */
    private LocalDateTime photoEtablissementMiseAJour;
    private boolean photoEtablissementValidee;
    private Long etablissementId;
    private boolean autorisationVerifiee;
}
