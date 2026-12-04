package tn.fss.gpc.soap.metier;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Arrondis utilisés dans les devis. */
public final class Arrondi {
    private Arrondi() {
    }

    /** Montant en dinars arrondi au millime (3 décimales). */
    public static double dinars(double v) {
        return BigDecimal.valueOf(v).setScale(3, RoundingMode.HALF_UP).doubleValue();
    }

    public static double un(double v) {
        return BigDecimal.valueOf(v).setScale(1, RoundingMode.HALF_UP).doubleValue();
    }

    public static double deux(double v) {
        return BigDecimal.valueOf(v).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
