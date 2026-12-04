package tn.fss.gpc.rest.metier;

import java.util.List;

/**
 * Erreur métier portant le code HTTP à renvoyer. La couche web la transforme en réponse JSON :
 * { "statut": 404, "erreur": "INTROUVABLE", "message": "...", "details": [...] }
 */
public class ErreurApi extends RuntimeException {

    private final int statut;
    private final String code;
    private final List<String> details;

    public ErreurApi(int statut, String code, String message, List<String> details) {
        super(message);
        this.statut = statut;
        this.code = code;
        this.details = details == null ? List.of() : details;
    }

    public ErreurApi(int statut, String code, String message) {
        this(statut, code, message, List.of());
    }

    /** 404 : la ressource demandée n'existe pas. */
    public static ErreurApi introuvable(String ressource, Object id) {
        return new ErreurApi(404, "INTROUVABLE", ressource + " " + id + " introuvable.");
    }

    /** 409 : l'opération viole une contrainte (doublon, ressource encore utilisée ...). */
    public static ErreurApi conflit(String message) {
        return new ErreurApi(409, "CONFLIT", message);
    }

    /** 400 : données envoyées invalides (liste de toutes les erreurs). */
    public static ErreurApi invalide(List<String> details) {
        return new ErreurApi(400, "DONNEES_INVALIDES", "Les données envoyées sont invalides.", details);
    }

    public int getStatut() { return statut; }
    public String getCode() { return code; }
    public List<String> getDetails() { return details; }
}
