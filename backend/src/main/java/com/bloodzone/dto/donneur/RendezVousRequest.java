package com.bloodzone.dto.donneur;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RendezVousRequest {
    @NotNull(message = "L'établissement est obligatoire")
    private Long profilEtablissementId;

    private Long demandeUrgenteId;

    @NotNull(message = "La date est obligatoire")
    private LocalDate dateRendezVous;

    @NotBlank(message = "Le créneau horaire est obligatoire")
    private String creneauHoraire;

    /** Vrai si le donneur vient du lien partagé par la famille. */
    private boolean viaPartage;
}
