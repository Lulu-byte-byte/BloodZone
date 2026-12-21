package com.bloodzone.dto.commun;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatistiquesPubliquesResponse {
    private long donneurs;
    private long etablissements;
    private long pochesRecueillies;
    private long demandesOuvertes;
    /** Demandes fermées parce que tous les donneurs ont été trouvés. */
    private long demandesCompletees;
    /** Villes où au moins un établissement vérifié est inscrit. */
    private long villes;
    private long pochesCeMois;
    /** Personnes venues donner grâce à un lien partagé. */
    private long venusParPartage;
    /** Délai médian, en heures, entre l'ouverture et la fin d'une demande complète. Absent sous 3 demandes. */
    private Long delaiMedianHeures;
}
