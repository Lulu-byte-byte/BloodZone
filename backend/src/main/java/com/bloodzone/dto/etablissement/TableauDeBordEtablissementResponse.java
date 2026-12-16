package com.bloodzone.dto.etablissement;

import com.bloodzone.dto.commun.PointMensuel;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TableauDeBordEtablissementResponse {
    private List<StockSangResponse> stocks;
    private long stockTotal;
    private List<String> groupesEnRupture;
    private long demandesUrgentesActives;
    private long rendezVousAujourdhui;
    private long rendezVousSemaine;
    private long rendezVousAConfirmer;
    private long donsEnAnalyse;
    private long donsCollectesMois;
    private long donsCollectesMoisPrecedent;
    /** Part des donneurs venus sur ceux attendus, en pourcentage ; nul tant qu'aucun rendez-vous n'est passé. */
    private Integer tauxPresence;
    private List<PointMensuel> donsParMois;
}
