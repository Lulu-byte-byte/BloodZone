package com.bloodzone.dto.commun;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointMensuel {
    /** Mois au format 2026-12. */
    private String mois;
    private long valeur;
}
