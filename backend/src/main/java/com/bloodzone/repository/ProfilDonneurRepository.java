package com.bloodzone.repository;

import com.bloodzone.entity.ProfilDonneur;
import com.bloodzone.entity.Utilisateur;
import com.bloodzone.entity.enums.GroupeSanguin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ProfilDonneurRepository extends JpaRepository<ProfilDonneur, Long> {
    Optional<ProfilDonneur> findByUtilisateur(Utilisateur utilisateur);
    Optional<ProfilDonneur> findByUtilisateurId(Long utilisateurId);
    List<ProfilDonneur> findByGroupeSanguinIn(Collection<GroupeSanguin> groupes);
}
