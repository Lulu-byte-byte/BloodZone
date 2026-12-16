package com.bloodzone.repository;

import com.bloodzone.entity.CodeActivation;
import com.bloodzone.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CodeActivationRepository extends JpaRepository<CodeActivation, Long> {
    List<CodeActivation> findByUtilisateurAndUtiliseFalseOrderByDateGenerationDesc(Utilisateur utilisateur);
}
