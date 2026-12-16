package com.bloodzone.dto.etablissement;

import jakarta.validation.constraints.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DonCreateRequest {
    @NotNull(message = "Le rendez-vous est obligatoire")
    private Long rendezVousId;

    @NotNull(message = "Le volume est obligatoire")
    @Min(value = 200, message = "Le volume doit être d'au moins 200 mL")
    @Max(value = 500, message = "Le volume ne peut pas dépasser 500 mL")
    private Integer quantiteMl;

    /** Groupe testé par la banque de sang. Obligatoire tant que le groupe du donneur n'a pas été vérifié. */
    private String groupeTeste;
}
