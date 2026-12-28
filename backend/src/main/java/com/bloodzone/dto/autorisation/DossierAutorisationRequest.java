package com.bloodzone.dto.autorisation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/** Ce que l'établissement déclare avec la copie de son acte. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DossierAutorisationRequest {
    /** PRIVE ou PUBLIC. */
    private String statutJuridique;
    private String numeroAutorisation;
    private LocalDate dateAutorisation;
    private String categorieAutorisation;
    private boolean declarationSurHonneur;
}
