package com.bloodzone.repository;

import com.bloodzone.entity.DemandeUrgente;
import com.bloodzone.entity.ProfilEtablissement;
import com.bloodzone.entity.enums.GroupeSanguin;
import com.bloodzone.entity.enums.StatutDemande;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface DemandeUrgenteRepository extends JpaRepository<DemandeUrgente, Long> {
    List<DemandeUrgente> findByProfilEtablissement(ProfilEtablissement profilEtablissement);
    List<DemandeUrgente> findByGroupeSanguinRechercheAndStatut(GroupeSanguin groupeSanguin, StatutDemande statut);
    long countByProfilEtablissementAndStatut(ProfilEtablissement profilEtablissement, StatutDemande statut);
    long countByStatut(StatutDemande statut);
    List<DemandeUrgente> findByStatutAndDateLimiteBefore(StatutDemande statut, LocalDateTime dateLimite);
}
