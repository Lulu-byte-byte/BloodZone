package com.bloodzone.dto.donneur;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreneauResponse {
    private String heure;
    private int placesRestantes;
}
