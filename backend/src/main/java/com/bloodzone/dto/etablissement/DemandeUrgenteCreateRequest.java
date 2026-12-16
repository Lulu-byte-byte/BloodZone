package com.bloodzone.dto.etablissement;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DemandeUrgenteCreateRequest {
    @NotBlank(message = "Le groupe sanguin est obligatoire")
    private String groupeSanguinRecherche;

    @NotNull(message = "Le nombre de poches est obligatoire")
    @Min(value = 1, message = "Il faut au moins une poche")
    @Max(value = 50, message = "Une demande ne peut pas dépasser 50 poches")
    private Integer quantiteNecessaire;

    @NotBlank(message = "Le niveau d'urgence est obligatoire")
    private String niveauUrgence;

    @Size(max = 500, message = "La description ne peut pas dépasser 500 caractères")
    private String description;

    @NotNull(message = "La date limite est obligatoire")
    private LocalDateTime dateLimite;
}
