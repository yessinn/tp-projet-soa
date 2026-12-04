package tn.fss.gpc.soap.service;

import jakarta.xml.ws.WebFault;

/**
 * SOAP Fault renvoyée quand la demande ne respecte pas une règle métier
 * (consommation hors bornes, toit trop petit ...). Elle apparaît dans le WSDL
 * comme un &lt;wsdl:fault name="DonneesInvalides"&gt;.
 */
@WebFault(name = "DonneesInvalides", targetNamespace = DevisService.NS)
public class DonneesInvalidesException extends Exception {

    private final ErreurGpc faultInfo;

    public DonneesInvalidesException(String message, ErreurGpc faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    public DonneesInvalidesException(String code, String message) {
        this(message, new ErreurGpc(code, message));
    }

    /** Méthode imposée par JAX-WS : le contenu de &lt;detail&gt;. */
    public ErreurGpc getFaultInfo() {
        return faultInfo;
    }
}
