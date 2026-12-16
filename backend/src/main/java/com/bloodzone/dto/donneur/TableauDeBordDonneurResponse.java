package com.bloodzone.dto.donneur;

import java.time.LocalDate;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TableauDeBordDonneurResponse {
    private long totalDons;
    private long pochesValidees;
    private long pochesEnAnalyse;
    private LocalDate dateDernierDon;
    private boolean eligibleMaintenant;
    private LocalDate prochaineDateEligibilite;
    /** Explication quand le don n'est pas possible aujourd'hui. */
    private String motifIneligibilite;
    private long demandesUrgentesActives;
    private String groupeSanguin;
    private boolean groupeVerifie;
    private List<String> receveursCompatibles;
    private RendezVousResponse prochainRendezVous;
}
