package com.bloodzone.dto.donneur;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DemandeUrgenteResponse {
    private Long id;
    private String groupeSanguinRecherche;
    private Integer quantiteNecessaire;
    private String niveauUrgence;
    private String description;
    private LocalDateTime dateCreation;
    private LocalDateTime dateLimite;
    private String statut;
    private String nomEtablissement;
    private String villeEtablissement;
    private Long profilEtablissementId;
}
