package com.bloodzone.dto.coordinateur;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UtilisateurResponse {
    private Long id;
    private String nom;
    private String email;
    private String role;
    private boolean compteActif;
    private String methodeConnexion;
    private LocalDateTime dateCreation;
    private String statutValidationEtablissement;
}
