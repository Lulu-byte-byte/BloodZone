package com.bloodzone.dto.etablissement;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DonCreateRequest {
    @NotNull
    private Long rendezVousId;

    @NotNull
    @Positive
    private Integer quantiteMl;
}
