package com.bloodzone.dto.etablissement;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockSangResponse {
    private Long id;
    private String groupeSanguin;
    private Integer quantitePoches;
    private LocalDateTime dateMiseAJour;
}
