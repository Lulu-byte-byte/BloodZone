package com.bloodzone.repository;

import com.bloodzone.entity.ProfilEtablissement;
import com.bloodzone.entity.Utilisateur;
import com.bloodzone.entity.enums.StatutValidation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface ProfilEtablissementRepository extends JpaRepository<ProfilEtablissement, Long> {
    Optional<ProfilEtablissement> findByUtilisateur(Utilisateur utilisateur);
    Optional<ProfilEtablissement> findByUtilisateurId(Long utilisateurId);
    /** Verrou pris avant de réserver un créneau, pour respecter sa capacité. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<ProfilEtablissement> findVerrouilleById(Long id);
    long countByStatutValidation(StatutValidation statutValidation);
    List<ProfilEtablissement> findByStatutValidation(StatutValidation statutValidation);
}
