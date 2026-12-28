package com.bloodzone.repository;

import com.bloodzone.entity.PhotoEtablissement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface PhotoEtablissementRepository extends JpaRepository<PhotoEtablissement, Long> {

    /** Seulement les photos approuvées, sans charger les images. */
    @Query("select p.etablissementId as etablissementId, p.dateMiseAJour as dateMiseAJour from PhotoEtablissement p where p.validee = true")
    List<Version> versions();

    @Query("select p.etablissementId as etablissementId, p.dateMiseAJour as dateMiseAJour from PhotoEtablissement p where p.validee is null or p.validee = false order by p.dateMiseAJour")
    List<Version> aVerifier();

    interface Version {
        Long getEtablissementId();
        LocalDateTime getDateMiseAJour();
    }
}
