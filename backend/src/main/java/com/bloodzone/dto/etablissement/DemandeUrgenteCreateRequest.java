package com.bloodzone.dto.etablissement;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DemandeUrgenteCreateRequest {
    @NotBlank
    private String groupeSanguinRecherche;

    @NotNull
    @Positive
    private Integer quantiteNecessaire;

    @NotBlank
    private String niveauUrgence;

    private String description;

    @NotNull
    private LocalDateTime dateLimite;
}
