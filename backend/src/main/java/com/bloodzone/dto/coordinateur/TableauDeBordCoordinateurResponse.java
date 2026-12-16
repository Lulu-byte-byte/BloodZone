package com.bloodzone.dto.coordinateur;

import com.bloodzone.dto.commun.PointMensuel;
import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TableauDeBordCoordinateurResponse {
    private long totalDonneurs;
    private long donneursEligibles;
    private long totalEtablissementsActifs;
    private long etablissementsEnAttente;
    private long totalDonsReseau;
    private long demandesUrgentesOuvertes;
    /** Poches recueillies sur poches demandées, toutes demandes confondues, en pourcentage. */
    private Integer tauxCouverture;
    /** Temps médian entre la publication d'une demande et le premier donneur inscrit, en minutes. */
    private Long delaiMedianPremierDonneur;
    private long donneursViaPartage;
    private Map<String, Long> repartitionParGroupeSanguin;
    private Map<String, Long> stockParGroupeSanguin;
    private List<PointMensuel> donsParMois;
}
