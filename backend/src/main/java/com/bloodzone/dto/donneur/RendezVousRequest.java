package com.bloodzone.dto.donneur;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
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
}
