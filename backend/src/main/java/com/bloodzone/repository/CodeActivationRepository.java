package com.bloodzone.repository;

import com.bloodzone.entity.CodeActivation;
import com.bloodzone.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CodeActivationRepository extends JpaRepository<CodeActivation, Long> {
    Optional<CodeActivation> findTopByUtilisateurAndUtiliseFalseOrderByDateGenerationDesc(Utilisateur utilisateur);
}
