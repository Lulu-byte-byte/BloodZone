package com.bloodzone.dto.etablissement;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TableauDeBordEtablissementResponse {
    private List<StockSangResponse> stocks;
    private long demandesUrgentesActives;
    private long rendezVousSemaine;
    private long donsCollectesMois;
}
