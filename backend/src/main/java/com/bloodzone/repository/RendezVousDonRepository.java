package com.bloodzone.repository;

import java.time.LocalDateTime;

import com.bloodzone.entity.DemandeUrgente;
import com.bloodzone.entity.ProfilDonneur;
import com.bloodzone.entity.ProfilEtablissement;
import com.bloodzone.entity.RendezVousDon;
import com.bloodzone.entity.enums.StatutRendezVous;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface RendezVousDonRepository extends JpaRepository<RendezVousDon, Long> {
    List<RendezVousDon> findByProfilDonneurOrderByDateRendezVousDesc(ProfilDonneur profilDonneur);
    List<RendezVousDon> findByProfilEtablissementOrderByDateRendezVousDesc(ProfilEtablissement profilEtablissement);
    List<RendezVousDon> findByDemandeUrgenteIn(Collection<DemandeUrgente> demandes);
    List<RendezVousDon> findByProfilEtablissementAndDateRendezVousAndStatutIn(ProfilEtablissement profilEtablissement, LocalDate date, Collection<StatutRendezVous> statuts);
    List<RendezVousDon> findByStatutInAndDateRendezVousBefore(Collection<StatutRendezVous> statuts, LocalDate date);
    boolean existsByProfilDonneurAndStatutInAndDateRendezVousGreaterThanEqual(ProfilDonneur profilDonneur, Collection<StatutRendezVous> statuts, LocalDate date);
    long countByProfilEtablissementAndStatutInAndDateRendezVousBetween(ProfilEtablissement profilEtablissement, Collection<StatutRendezVous> statuts, LocalDate debut, LocalDate fin);
    long countByProfilEtablissementAndStatut(ProfilEtablissement profilEtablissement, StatutRendezVous statut);
    long countByProfilEtablissementAndStatutAndDateRendezVousGreaterThanEqual(ProfilEtablissement profilEtablissement, StatutRendezVous statut, LocalDate date);
    long countByViaPartageTrue();
    List<RendezVousDon> findTop8ByDateCreationAfterAndStatutNotOrderByDateCreationDesc(LocalDateTime depuis, StatutRendezVous statut);
}
