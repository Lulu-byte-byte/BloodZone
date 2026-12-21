package com.bloodzone.repository;

import com.bloodzone.entity.enums.MotifCloture;

import com.bloodzone.entity.DemandeUrgente;
import com.bloodzone.entity.ProfilEtablissement;
import com.bloodzone.entity.enums.GroupeSanguin;
import com.bloodzone.entity.enums.StatutDemande;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface DemandeUrgenteRepository extends JpaRepository<DemandeUrgente, Long> {
    List<DemandeUrgente> findByProfilEtablissementOrderByDateCreationDesc(ProfilEtablissement profilEtablissement);
    List<DemandeUrgente> findAllByOrderByDateCreationDesc();
    List<DemandeUrgente> findByGroupeSanguinRechercheInAndStatutAndDateLimiteAfter(Collection<GroupeSanguin> groupes, StatutDemande statut, LocalDateTime maintenant);
    Optional<DemandeUrgente> findByCodePartage(String codePartage);
    List<DemandeUrgente> findByStatutAndDateLimiteAfter(StatutDemande statut, LocalDateTime maintenant);
    long countByProfilEtablissementAndStatut(ProfilEtablissement profilEtablissement, StatutDemande statut);
    long countByStatut(StatutDemande statut);
    long countByMotifCloture(MotifCloture motif);
    List<DemandeUrgente> findByMotifCloture(MotifCloture motif);
    List<DemandeUrgente> findTop8ByMotifClotureAndDateClotureAfterOrderByDateClotureDesc(MotifCloture motif, LocalDateTime depuis);
    List<DemandeUrgente> findTop8ByDateCreationAfterOrderByDateCreationDesc(LocalDateTime depuis);
    List<DemandeUrgente> findByStatutAndDateLimiteBefore(StatutDemande statut, LocalDateTime dateLimite);

    /** Verrou : deux donneurs ne peuvent pas prendre la dernière place en même temps. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<DemandeUrgente> findVerrouilleeById(Long id);
}
