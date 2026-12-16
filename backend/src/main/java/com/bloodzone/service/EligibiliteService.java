package com.bloodzone.service;

import com.bloodzone.entity.ProfilDonneur;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Seul endroit où sont appliquées les règles de don. L'entretien médical sur place reste décisif. */
@Service
public class EligibiliteService {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final Clock horloge;
    private final int delaiJours;
    private final int ageMin;
    private final int ageMax;

    public EligibiliteService(Clock horloge,
                              @Value("${app.don.delai-jours}") int delaiJours,
                              @Value("${app.don.age-min}") int ageMin,
                              @Value("${app.don.age-max}") int ageMax) {
        this.horloge = horloge;
        this.delaiJours = delaiJours;
        this.ageMin = ageMin;
        this.ageMax = ageMax;
    }

    /** prochaineDate est nulle quand aucune date ne peut être proposée. */
    public record Eligibilite(boolean eligible, LocalDate prochaineDate, String motif) {
    }

    public Eligibilite aujourdhui(ProfilDonneur donneur) {
        return le(donneur, LocalDate.now(horloge));
    }

    public Eligibilite le(ProfilDonneur donneur, LocalDate jour) {
        if (donneur.getDateNaissance() == null) {
            return new Eligibilite(false, null, "Renseignez votre date de naissance dans votre profil");
        }
        LocalDate majorite = donneur.getDateNaissance().plusYears(ageMin);
        LocalDate finAge = donneur.getDateNaissance().plusYears(ageMax + 1L);
        LocalDate apresDernierDon = prochainDonPossible(donneur);

        LocalDate prochaine = apresDernierDon != null && apresDernierDon.isAfter(majorite) ? apresDernierDon : majorite;
        if (!prochaine.isBefore(finAge) || !jour.isBefore(finAge)) {
            return new Eligibilite(false, null, "Le don est ouvert jusqu'à " + ageMax + " ans");
        }
        if (jour.isBefore(majorite)) {
            return new Eligibilite(false, prochaine, "Il faut avoir au moins " + ageMin + " ans pour donner");
        }
        if (jour.isBefore(prochaine)) {
            return new Eligibilite(false, prochaine, "Il faut attendre " + delaiJours
                    + " jours entre deux dons : possible à partir du " + prochaine.format(FORMAT));
        }
        return new Eligibilite(true, null, null);
    }

    public LocalDate prochainDonPossible(ProfilDonneur donneur) {
        return donneur.getDateDernierDon() == null ? null : donneur.getDateDernierDon().plusDays(delaiJours);
    }
}
