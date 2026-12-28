package com.bloodzone.dto.autorisation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Les cinq contrôles du coordinateur. Tous sont obligatoires pour valider. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VerificationAutorisationRequest {
    private boolean nomEtVilleConformes;
    private boolean numeroEtDateConformes;
    private boolean cachetEtSignatureLisibles;
    private boolean appelEtablissementFait;
    /** Coché quand le coordinateur n'avait pas de doute, ou après confirmation par la délégation régionale. */
    private boolean delegationConsulteeOuSansDoute;

    public boolean complete() {
        return nomEtVilleConformes && numeroEtDateConformes && cachetEtSignatureLisibles
                && appelEtablissementFait && delegationConsulteeOuSansDoute;
    }
}
