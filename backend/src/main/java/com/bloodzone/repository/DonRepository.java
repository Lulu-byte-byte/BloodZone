package com.bloodzone.repository;

import com.bloodzone.entity.Don;
import com.bloodzone.entity.ProfilDonneur;
import com.bloodzone.entity.ProfilEtablissement;
import com.bloodzone.entity.enums.StatutValidationDon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DonRepository extends JpaRepository<Don, Long> {
    List<Don> findByProfilDonneurOrderByDateDonDesc(ProfilDonneur profilDonneur);
    List<Don> findByProfilEtablissementOrderByDateDonDesc(ProfilEtablissement profilEtablissement);
    List<Don> findByProfilEtablissementAndDateDonGreaterThanEqual(ProfilEtablissement profilEtablissement, LocalDate debut);
    List<Don> findByDateDonGreaterThanEqual(LocalDate debut);
    long countByProfilEtablissementAndStatutValidation(ProfilEtablissement profilEtablissement, StatutValidationDon statut);
    long countByStatutValidationNot(StatutValidationDon statut);
    long countByDateDonBetweenAndStatutValidationNot(LocalDate debut, LocalDate fin, StatutValidationDon statut);
}
