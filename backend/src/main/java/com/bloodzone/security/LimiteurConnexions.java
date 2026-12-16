package com.bloodzone.security;

import com.bloodzone.exception.TropDeTentativesException;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Freine les essais de mots de passe. Deux seuils : strict pour un même visiteur, plus large pour un compte
 * attaqué depuis plusieurs adresses, afin qu'un inconnu ne puisse pas facilement bloquer quelqu'un d'autre.
 * En mémoire : suffisant tant qu'une seule instance du backend tourne.
 */
@Component
@RequiredArgsConstructor
public class LimiteurConnexions {

    private static final Duration FENETRE = Duration.ofMinutes(15);
    private static final int MAX_PAR_VISITEUR = 5;
    private static final int MAX_PAR_COMPTE = 30;

    private final Clock horloge;
    private final Map<String, Deque<Instant>> echecs = new ConcurrentHashMap<>();

    public void verifier(String email, String adresse) {
        if (compter(cleVisiteur(email, adresse)) >= MAX_PAR_VISITEUR || compter(cleCompte(email)) >= MAX_PAR_COMPTE) {
            throw new TropDeTentativesException("Trop d'essais. Patientez 15 minutes ou choisissez un nouveau mot de passe.");
        }
    }

    public void echec(String email, String adresse) {
        ajouter(cleVisiteur(email, adresse));
        ajouter(cleCompte(email));
    }

    /** Après une connexion réussie ou un nouveau mot de passe. */
    public void reussite(String email) {
        String compte = cleCompte(email);
        echecs.keySet().removeIf(cle -> cle.equals(compte) || cle.startsWith(compte + "|"));
    }

    private static String cleCompte(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String cleVisiteur(String email, String adresse) {
        return cleCompte(email) + "|" + adresse;
    }

    private void ajouter(String cle) {
        echecs.compute(cle, (k, dates) -> {
            Deque<Instant> liste = dates == null ? new ArrayDeque<>() : dates;
            retirerAnciens(liste);
            liste.addLast(horloge.instant());
            return liste;
        });
    }

    private int compter(String cle) {
        int[] total = {0};
        echecs.computeIfPresent(cle, (k, dates) -> {
            retirerAnciens(dates);
            total[0] = dates.size();
            return dates.isEmpty() ? null : dates;
        });
        return total[0];
    }

    private void retirerAnciens(Deque<Instant> dates) {
        Instant limite = horloge.instant().minus(FENETRE);
        while (!dates.isEmpty() && dates.peekFirst().isBefore(limite)) dates.removeFirst();
    }

    @Scheduled(fixedDelay = 600_000)
    public void nettoyer() {
        echecs.keySet().forEach(this::compter);
    }
}
