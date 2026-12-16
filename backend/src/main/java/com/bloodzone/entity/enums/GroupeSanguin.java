package com.bloodzone.entity.enums;

import java.util.Arrays;
import java.util.List;

public enum GroupeSanguin {
    A_POSITIF("A+", true, false, true),
    A_NEGATIF("A-", true, false, false),
    B_POSITIF("B+", false, true, true),
    B_NEGATIF("B-", false, true, false),
    AB_POSITIF("AB+", true, true, true),
    AB_NEGATIF("AB-", true, true, false),
    O_POSITIF("O+", false, false, true),
    O_NEGATIF("O-", false, false, false);

    private final String libelle;
    private final boolean antigeneA;
    private final boolean antigeneB;
    private final boolean rhesus;

    GroupeSanguin(String libelle, boolean antigeneA, boolean antigeneB, boolean rhesus) {
        this.libelle = libelle;
        this.antigeneA = antigeneA;
        this.antigeneB = antigeneB;
        this.rhesus = rhesus;
    }

    public String getLibelle() {
        return libelle;
    }

    /**
     * Compatibilité des globules rouges : le receveur doit posséder chaque antigène du donneur.
     * La compatibilité finale reste toujours vérifiée par la banque de sang.
     */
    public boolean peutDonnerA(GroupeSanguin receveur) {
        return (!antigeneA || receveur.antigeneA)
                && (!antigeneB || receveur.antigeneB)
                && (!rhesus || receveur.rhesus);
    }

    /** Groupes qui peuvent recevoir ce sang. */
    public List<GroupeSanguin> receveursCompatibles() {
        return Arrays.stream(values()).filter(this::peutDonnerA).toList();
    }

    /** Groupes qui peuvent donner à une personne de ce groupe. */
    public List<GroupeSanguin> donneursCompatibles() {
        return Arrays.stream(values()).filter(g -> g.peutDonnerA(this)).toList();
    }
}
