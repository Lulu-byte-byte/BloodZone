package com.bloodzone.dto.donneur;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EtablissementResponse {
    private Long id;
    private String nom;
    private String type;
    private String ville;
    private String adresse;
    private String telephone;
}
