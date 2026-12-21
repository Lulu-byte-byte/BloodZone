package com.bloodzone.repository;

import com.bloodzone.entity.HistoriqueEmail;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistoriqueEmailRepository extends JpaRepository<HistoriqueEmail, Long> {
    void deleteByDestinataireIgnoreCase(String destinataire);
}
