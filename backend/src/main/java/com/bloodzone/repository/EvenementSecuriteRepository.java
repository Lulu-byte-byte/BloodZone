package com.bloodzone.repository;

import com.bloodzone.entity.EvenementSecurite;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvenementSecuriteRepository extends JpaRepository<EvenementSecurite, Long> {
    List<EvenementSecurite> findTop100ByOrderByDateActionDesc();
}
