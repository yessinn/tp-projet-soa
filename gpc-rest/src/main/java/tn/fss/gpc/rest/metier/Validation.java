package tn.fss.gpc.rest.metier;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Petit validateur qui accumule toutes les erreurs, puis lève une seule ErreurApi 400. */
public class Validation {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[a-zA-Z]{2,}$");
    private static final Pattern TELEPHONE = Pattern.compile("^[0-9 +]{8,20}$");
    private static final Pattern SKU = Pattern.compile("^[A-Z]{2,5}(-[A-Z0-9.]{1,6}){1,2}$");

    private final List<String> erreurs = new ArrayList<>();

    public Validation texte(String champ, String valeur, int min, int max) {
        if (valeur == null || valeur.isBlank()) {
            erreurs.add(champ + " est obligatoire.");
        } else if (valeur.trim().length() < min || valeur.trim().length() > max) {
            erreurs.add(champ + " doit contenir entre " + min + " et " + max + " caractères.");
        }
        return this;
    }

    public Validation email(String champ, String valeur) {
        if (valeur != null && !valeur.isBlank() && !EMAIL.matcher(valeur.trim()).matches()) {
            erreurs.add(champ + " n'est pas une adresse email valide.");
        }
        return this;
    }

    public Validation telephone(String champ, String valeur) {
        if (valeur != null && !valeur.isBlank() && !TELEPHONE.matcher(valeur.trim()).matches()) {
            erreurs.add(champ + " doit contenir 8 à 20 chiffres.");
        }
        return this;
    }

    public Validation sku(String champ, String valeur) {
        if (valeur != null && !valeur.isBlank() && !SKU.matcher(valeur.trim()).matches()) {
            erreurs.add(champ + " doit avoir la forme PV-450, INV-3.6 ou CAB-EARTH-6 (majuscules).");
        }
        return this;
    }

    public Validation nombre(String champ, Number valeur, double min, double max) {
        if (valeur == null) {
            erreurs.add(champ + " est obligatoire.");
        } else if (valeur.doubleValue() < min || valeur.doubleValue() > max) {
            erreurs.add(champ + " doit être compris entre " + fmt(min) + " et " + fmt(max) + ".");
        }
        return this;
    }

    public Validation parmi(String champ, String valeur, Set<String> valeurs) {
        if (valeur == null || valeur.isBlank()) {
            erreurs.add(champ + " est obligatoire.");
        } else if (!valeurs.contains(valeur.trim())) {
            erreurs.add(champ + " doit être l'une des valeurs " + valeurs + ".");
        }
        return this;
    }

    public Validation si(boolean condition, String erreur) {
        if (condition) {
            erreurs.add(erreur);
        }
        return this;
    }

    public void verifier() {
        if (!erreurs.isEmpty()) {
            throw ErreurApi.invalide(erreurs);
        }
    }

    private static String fmt(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(v);
    }
}
