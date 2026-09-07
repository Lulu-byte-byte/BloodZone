package com.bloodzone.dto.coordinateur;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TableauDeBordCoordinateurResponse {
    private long totalDonneurs;
    private long totalEtablissementsActifs;
    private long totalDonsReseau;
    private long demandesUrgentesOuvertes;
    private Map<String, Long> repartitionParGroupeSanguin;
}
