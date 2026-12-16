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
}
