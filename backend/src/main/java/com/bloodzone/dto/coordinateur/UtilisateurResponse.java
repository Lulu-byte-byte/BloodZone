package com.bloodzone.dto.coordinateur;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UtilisateurResponse {
    private Long id;
    private String nom;
    private String email;
    private String role;
    private boolean compteActif;
    private boolean suspendu;
    private String methodeConnexion;
    private LocalDateTime dateCreation;
    private LocalDateTime derniereConnexion;
    private String statutValidationEtablissement;
    private String nomEtablissement;
    private String ville;
    private String telephone;
}
