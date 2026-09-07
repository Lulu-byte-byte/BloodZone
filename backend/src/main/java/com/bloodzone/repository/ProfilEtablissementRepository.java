package com.bloodzone.repository;

import com.bloodzone.entity.ProfilEtablissement;
import com.bloodzone.entity.Utilisateur;
import com.bloodzone.entity.enums.StatutValidation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProfilEtablissementRepository extends JpaRepository<ProfilEtablissement, Long> {
    Optional<ProfilEtablissement> findByUtilisateur(Utilisateur utilisateur);
    Optional<ProfilEtablissement> findByUtilisateurId(Long utilisateurId);
    long countByStatutValidation(StatutValidation statutValidation);
    List<ProfilEtablissement> findByStatutValidation(StatutValidation statutValidation);
}
