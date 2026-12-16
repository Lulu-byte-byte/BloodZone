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
public class AnalyseRequest {
    @NotNull(message = "Le résultat est obligatoire")
    private Boolean conforme;
}
