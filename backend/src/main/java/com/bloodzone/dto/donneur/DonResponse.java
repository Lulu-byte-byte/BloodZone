package com.bloodzone.dto.donneur;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DonResponse {
    private Long id;
    private LocalDate dateDon;
    private LocalDate dateAnalyse;
    private Integer quantiteMl;
    private String groupeSanguin;
    private String statutValidation;
    private String nomEtablissement;
    private String nomDonneur;
}
