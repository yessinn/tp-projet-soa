package tn.fss.gpc.soap.catalogue;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;
import tn.fss.gpc.soap.metier.Composant;

import java.util.ArrayList;
import java.util.List;

/**
 * Racine du document catalogue.xml, vue par JAXB.
 * Seuls les composants sont mappés : entrepôts et fournisseurs restent lisibles par XPath.
 */
@XmlRootElement(name = "catalogue")
@XmlAccessorType(XmlAccessType.FIELD)
public class Catalogue {

    @XmlAttribute private String entreprise;
    @XmlAttribute private String devise;
    @XmlAttribute private String dateMiseAJour;

    @XmlElementWrapper(name = "composants")
    @XmlElement(name = "composant")
    private List<Composant> composants = new ArrayList<>();

    public String getEntreprise() { return entreprise; }
    public String getDevise() { return devise; }
    public String getDateMiseAJour() { return dateMiseAJour; }
    public List<Composant> getComposants() { return composants; }
}
