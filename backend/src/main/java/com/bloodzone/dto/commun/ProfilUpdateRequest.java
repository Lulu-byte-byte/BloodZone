package com.bloodzone.dto.commun;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfilUpdateRequest {
    private String nom;

    // donneur
    private String groupeSanguin;
    private LocalDate dateDernierDon;
    private Boolean alertesEmail;
    private LocalDate dateNaissance;
    private String ville;
    private String telephone;

    // etablissement
    private String nomEtablissement;
    private String adresse;
    private String repere;
    private String horaires;
}
