package com.bloodzone.repository;

import com.bloodzone.entity.PieceAutorisation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PieceAutorisationRepository extends JpaRepository<PieceAutorisation, Long> {

    /** Sans charger le document lui-même. */
    @Query("select p.etablissementId as etablissementId, p.typeContenu as typeContenu, p.tailleOctets as tailleOctets, p.dateDepot as dateDepot from PieceAutorisation p")
    List<Resume> resumes();

    @Query("select p.etablissementId as etablissementId, p.typeContenu as typeContenu, p.tailleOctets as tailleOctets, p.dateDepot as dateDepot from PieceAutorisation p where p.etablissementId = :id")
    Optional<Resume> resume(Long id);

    interface Resume {
        Long getEtablissementId();
        String getTypeContenu();
        long getTailleOctets();
        LocalDateTime getDateDepot();
    }
}
