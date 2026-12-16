package com.bloodzone.service;

import com.bloodzone.dto.commun.PointMensuel;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Nombre d'éléments par mois, mois sans activité compris. */
final class SerieMensuelle {

    static final int MOIS = 6;

    private SerieMensuelle() {
    }

    static LocalDate debut(LocalDate aujourdhui) {
        return YearMonth.from(aujourdhui).minusMonths(MOIS - 1L).atDay(1);
    }

    static List<PointMensuel> compter(Collection<LocalDate> dates, LocalDate aujourdhui) {
        Map<YearMonth, Long> parMois = dates.stream().collect(Collectors.groupingBy(YearMonth::from, Collectors.counting()));
        YearMonth premier = YearMonth.from(debut(aujourdhui));
        return IntStream.range(0, MOIS).mapToObj(premier::plusMonths)
                .map(m -> new PointMensuel(m.toString(), parMois.getOrDefault(m, 0L)))
                .toList();
    }
}
