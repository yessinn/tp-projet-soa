package tn.fss.gpc.soap.metier;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlType;

/** Une ligne du kit chiffré : un composant, sa quantité et son prix de vente. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ligneDevis", propOrder = {"designation", "quantite", "prixUnitaire", "total"})
public class LigneDevis {

    @XmlAttribute(required = true)
    private String sku;
    private String designation;
    private int quantite;
    /** Prix de vente unitaire HT (prix catalogue + marge), TND. */
    private double prixUnitaire;
    private double total;

    public LigneDevis() {
    }

    public LigneDevis(String sku, String designation, int quantite, double prixUnitaire) {
        this.sku = sku;
        this.designation = designation;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.total = Arrondi.dinars(prixUnitaire * quantite);
    }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    public double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(double prixUnitaire) { this.prixUnitaire = prixUnitaire; }
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
}
