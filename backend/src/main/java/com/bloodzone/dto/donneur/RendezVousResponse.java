package com.bloodzone.dto.donneur;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RendezVousResponse {
    private Long id;
    private String nomDonneur;
    private String nomEtablissement;
    private LocalDate dateRendezVous;
    private String creneauHoraire;
    private String statut;
}
