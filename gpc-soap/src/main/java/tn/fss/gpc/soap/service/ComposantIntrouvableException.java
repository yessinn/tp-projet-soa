package tn.fss.gpc.soap.service;

import jakarta.xml.ws.WebFault;

/** SOAP Fault renvoyée quand un SKU demandé n'existe pas dans le catalogue. */
@WebFault(name = "ComposantIntrouvable", targetNamespace = DevisService.NS)
public class ComposantIntrouvableException extends Exception {

    private final ErreurGpc faultInfo;

    public ComposantIntrouvableException(String message, ErreurGpc faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    public ComposantIntrouvableException(String sku) {
        this("Aucun composant de SKU '" + sku + "' dans le catalogue.",
                new ErreurGpc("COMPOSANT_INTROUVABLE", "Aucun composant de SKU '" + sku + "' dans le catalogue."));
    }

    public ErreurGpc getFaultInfo() {
        return faultInfo;
    }
}
