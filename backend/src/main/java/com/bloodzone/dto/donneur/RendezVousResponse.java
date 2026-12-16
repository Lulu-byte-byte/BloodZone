package com.bloodzone.dto.donneur;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RendezVousResponse {
    private Long id;
    private String nomDonneur;
    private String telephoneDonneur;
    private String groupeSanguin;
    private boolean groupeVerifie;
    private Long profilEtablissementId;
    private String nomEtablissement;
    private String adresseEtablissement;
    private String villeEtablissement;
    private Long demandeUrgenteId;
    private String groupeDemande;
    private LocalDate dateRendezVous;
    private String creneauHoraire;
    private String statut;
}
