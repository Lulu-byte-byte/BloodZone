package com.bloodzone.service;

import com.bloodzone.dto.coordinateur.EvenementSecuriteResponse;
import com.bloodzone.entity.EvenementSecurite;
import com.bloodzone.entity.enums.ActionSecurite;
import com.bloodzone.repository.EvenementSecuriteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JournalService {

    private final EvenementSecuriteRepository evenementSecuriteRepository;
    private final Clock horloge;

    public void noter(ActionSecurite action, String auteur, String cible) {
        evenementSecuriteRepository.save(EvenementSecurite.builder()
                .dateAction(LocalDateTime.now(horloge))
                .action(action)
                .auteur(auteur)
                .cible(cible)
                .build());
    }

    public List<EvenementSecuriteResponse> derniers() {
        return evenementSecuriteRepository.findTop100ByOrderByDateActionDesc().stream()
                .map(e -> new EvenementSecuriteResponse(e.getId(), e.getDateAction(), e.getAction().name(), e.getAuteur(), e.getCible()))
                .toList();
    }
}
