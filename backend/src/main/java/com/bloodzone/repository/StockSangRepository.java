package com.bloodzone.repository;

import com.bloodzone.entity.ProfilEtablissement;
import com.bloodzone.entity.StockSang;
import com.bloodzone.entity.enums.GroupeSanguin;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface StockSangRepository extends JpaRepository<StockSang, Long> {
    List<StockSang> findByProfilEtablissement(ProfilEtablissement profilEtablissement);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<StockSang> findByProfilEtablissementAndGroupeSanguin(ProfilEtablissement profilEtablissement, GroupeSanguin groupeSanguin);
}
