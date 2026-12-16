package com.bloodzone.service;

import com.bloodzone.dto.donneur.DonResponse;
import com.bloodzone.dto.donneur.RendezVousResponse;
import com.bloodzone.entity.Don;
import com.bloodzone.entity.ProfilDonneur;
import com.bloodzone.entity.ProfilEtablissement;
import com.bloodzone.entity.RendezVousDon;

final class RendezVousMapper {

    private RendezVousMapper() {
    }

    static RendezVousResponse versDto(RendezVousDon r) {
        ProfilDonneur d = r.getProfilDonneur();
        ProfilEtablissement e = r.getProfilEtablissement();
        return RendezVousResponse.builder()
                .id(r.getId())
                .nomDonneur(d.getUtilisateur().getNom())
                .telephoneDonneur(d.getTelephone())
                .groupeSanguin(d.getGroupeSanguin() != null ? d.getGroupeSanguin().getLibelle() : null)
                .groupeVerifie(d.aGroupeVerifie())
                .profilEtablissementId(e.getId())
                .nomEtablissement(e.getNomEtablissement())
                .adresseEtablissement(e.getAdresse())
                .villeEtablissement(e.getVille())
                .demandeUrgenteId(r.getDemandeUrgente() != null ? r.getDemandeUrgente().getId() : null)
                .groupeDemande(r.getDemandeUrgente() != null ? r.getDemandeUrgente().getGroupeSanguinRecherche().getLibelle() : null)
                .dateRendezVous(r.getDateRendezVous())
                .creneauHoraire(r.getCreneauHoraire())
                .statut(r.getStatut().name())
                .build();
    }

    static DonResponse versDto(Don d) {
        return DonResponse.builder()
                .id(d.getId())
                .dateDon(d.getDateDon())
                .dateAnalyse(d.getDateAnalyse())
                .quantiteMl(d.getQuantiteMl())
                .groupeSanguin(d.getGroupeSanguin().getLibelle())
                .statutValidation(d.getStatutValidation().name())
                .nomEtablissement(d.getProfilEtablissement().getNomEtablissement())
                .nomDonneur(d.getProfilDonneur().getUtilisateur().getNom())
                .build();
    }
}
