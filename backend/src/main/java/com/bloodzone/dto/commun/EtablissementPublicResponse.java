package com.bloodzone.dto.commun;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** Un établissement du réseau, tel que le voit une personne non connectée. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EtablissementPublicResponse {
    private Long id;
    private String nom;
    private String type;
    private String ville;
    private String adresse;
    private String telephone;
    private String repere;
    private String horaires;
    /** Change à chaque nouvelle photo ; nul si aucune photo. */
    private LocalDateTime photoMiseAJour;
    private boolean autorisationVerifiee;
    private long demandesOuvertes;
    private long demandesUrgentes;
}
