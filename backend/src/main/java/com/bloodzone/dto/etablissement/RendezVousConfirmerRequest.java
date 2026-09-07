package com.bloodzone.dto.etablissement;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RendezVousConfirmerRequest {
    @NotBlank(message = "Le statut est obligatoire")
    private String statut;
}
