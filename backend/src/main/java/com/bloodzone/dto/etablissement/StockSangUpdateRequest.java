package com.bloodzone.dto.etablissement;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class StockSangUpdateRequest {
    @NotNull
    @PositiveOrZero(message = "La quantité ne peut pas être négative")
    private Integer quantitePoches;
}
