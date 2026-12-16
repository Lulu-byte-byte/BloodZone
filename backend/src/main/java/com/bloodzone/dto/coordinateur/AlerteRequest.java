package com.bloodzone.dto.coordinateur;

import jakarta.validation.constraints.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlerteRequest {
    @NotBlank(message = "Choisissez un groupe ou tous les donneurs")
    private String groupeSanguin;

    @NotBlank(message = "Le message est obligatoire")
    @Size(max = 500, message = "Le message ne peut pas dépasser 500 caractères")
    private String message;
}
