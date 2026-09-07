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
public class DonResponse {
    private Long id;
    private LocalDate dateDon;
    private Integer quantiteMl;
    private String groupeSanguin;
    private String statutValidation;
    private String nomEtablissement;
}
