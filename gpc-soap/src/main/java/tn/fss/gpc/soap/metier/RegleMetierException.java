package tn.fss.gpc.soap.metier;

/**
 * Erreur de la couche métier (données refusées par une règle).
 * La couche service la traduit en SOAP Fault ; la couche métier ne connaît pas SOAP.
 */
public class RegleMetierException extends RuntimeException {

    private final String code;

    public RegleMetierException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
