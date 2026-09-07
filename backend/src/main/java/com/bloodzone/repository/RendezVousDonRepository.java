package com.bloodzone.repository;

import com.bloodzone.entity.ProfilDonneur;
import com.bloodzone.entity.ProfilEtablissement;
import com.bloodzone.entity.RendezVousDon;
import com.bloodzone.entity.enums.StatutRendezVous;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface RendezVousDonRepository extends JpaRepository<RendezVousDon, Long> {
    List<RendezVousDon> findByProfilDonneur(ProfilDonneur profilDonneur);
    List<RendezVousDon> findByProfilEtablissement(ProfilEtablissement profilEtablissement);
    long countByProfilEtablissementAndDateRendezVousBetween(ProfilEtablissement profilEtablissement, LocalDate debut, LocalDate fin);
    long countByProfilEtablissementAndStatut(ProfilEtablissement profilEtablissement, StatutRendezVous statut);
}
