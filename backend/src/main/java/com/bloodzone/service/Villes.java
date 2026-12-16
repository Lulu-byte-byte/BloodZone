package com.bloodzone.service;

import java.text.Normalizer;
import java.util.Locale;

/** Compare des villes saisies à la main : « Yaoundé », « yaounde » et « YAOUNDÉ » désignent la même. */
final class Villes {

    private Villes() {
    }

    static boolean memeVille(String a, String b) {
        return a != null && b != null && !a.isBlank() && normaliser(a).equals(normaliser(b));
    }

    private static String normaliser(String ville) {
        return Normalizer.normalize(ville, Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
    }
}
