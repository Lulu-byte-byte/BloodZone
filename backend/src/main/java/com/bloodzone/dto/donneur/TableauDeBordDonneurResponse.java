package com.bloodzone.dto.donneur;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TableauDeBordDonneurResponse {
    private long totalDons;
    private boolean eligibleMaintenant;
    private LocalDate prochaineDateEligibilite;
    private long viesSauvees;
    private long demandesUrgentesActives;
    private String groupeSanguin;
}
