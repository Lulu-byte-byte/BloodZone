package com.bloodzone.repository;

import com.bloodzone.entity.Don;
import com.bloodzone.entity.ProfilDonneur;
import com.bloodzone.entity.ProfilEtablissement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DonRepository extends JpaRepository<Don, Long> {
    List<Don> findByProfilDonneur(ProfilDonneur profilDonneur);
    List<Don> findByProfilEtablissement(ProfilEtablissement profilEtablissement);
    long countByProfilDonneur(ProfilDonneur profilDonneur);
    long countByProfilEtablissementAndDateDonBetween(ProfilEtablissement profilEtablissement, LocalDate debut, LocalDate fin);
    long countByDateDonBetween(LocalDate debut, LocalDate fin);
}
