package com.bloodzone.repository;

import com.bloodzone.entity.MessageContact;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageContactRepository extends JpaRepository<MessageContact, Long> {
    List<MessageContact> findTop200ByOrderByDateEnvoiDesc();
    long countByTraiteFalse();
}
