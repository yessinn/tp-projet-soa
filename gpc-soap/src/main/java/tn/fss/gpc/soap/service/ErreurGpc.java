package tn.fss.gpc.soap.service;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Détail d'une SOAP Fault (élément &lt;detail&gt;) : un code stable pour les programmes
 * et un message lisible pour l'utilisateur.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "erreurGpc", propOrder = {"code", "message"})
public class ErreurGpc {

    private String code;
    private String message;

    public ErreurGpc() {
    }

    public ErreurGpc(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
