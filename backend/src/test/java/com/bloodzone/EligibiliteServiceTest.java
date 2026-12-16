package com.bloodzone;

import com.bloodzone.entity.ProfilDonneur;
import com.bloodzone.service.EligibiliteService;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;

class EligibiliteServiceTest {

    private static final LocalDate JOUR = LocalDate.of(2026, 12, 16);
    private final EligibiliteService service = new EligibiliteService(
            Clock.fixed(Instant.parse("2026-12-16T08:00:00Z"), ZoneId.of("Africa/Douala")), 90, 18, 60);

    private boolean eligible(LocalDate naissance, LocalDate dernierDon) {
        return service.aujourdhui(ProfilDonneur.builder().dateNaissance(naissance).dateDernierDon(dernierDon).build()).eligible();
    }

    @Test
    void age() {
        assertThat(eligible(null, null)).isFalse();
        assertThat(eligible(JOUR.minusYears(18), null)).isTrue();
        assertThat(eligible(JOUR.minusYears(18).plusDays(1), null)).isFalse();
        assertThat(eligible(JOUR.minusYears(61).plusDays(1), null)).isTrue();
        assertThat(eligible(JOUR.minusYears(61), null)).isFalse();
    }

    @Test
    void delaiEntreDeuxDons() {
        LocalDate naissance = LocalDate.of(1995, 1, 1);
        assertThat(eligible(naissance, JOUR.minusDays(89))).isFalse();
        assertThat(eligible(naissance, JOUR.minusDays(90))).isTrue();
    }
}
