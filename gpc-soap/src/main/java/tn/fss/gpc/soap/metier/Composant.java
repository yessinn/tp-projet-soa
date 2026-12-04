package tn.fss.gpc.soap.metier;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlAttribute;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.XmlValue;

/**
 * Objet métier « composant du catalogue ».
 * Les annotations JAXB décrivent sa forme XML : le même mapping sert à lire catalogue.xml
 * et à envoyer un composant dans une réponse SOAP.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "composant", propOrder = {"designation", "marque", "prixUnitaire", "stock",
        "emplacement", "poidsKg", "delaiLivraisonJours", "caracteristiques"})
public class Composant {

    @XmlAttribute(required = true) private String sku;
    @XmlAttribute(required = true) private String categorie;
    @XmlAttribute(required = true) private String entrepot;
    @XmlAttribute private String fournisseur;

    @XmlElement(required = true) private String designation;
    @XmlElement(required = true) private String marque;
    @XmlElement(required = true) private double prixUnitaire;
    @XmlElement(required = true) private Stock stock;
    private String emplacement;
    private double poidsKg;
    private int delaiLivraisonJours;
    private Caracteristiques caracteristiques;

    /** Quantité en stock (valeur) avec son unité et son seuil minimum (attributs). */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "stock")
    public static class Stock {
        @XmlValue private int quantite;
        @XmlAttribute private String unite;
        @XmlAttribute private int minimum;

        public int getQuantite() { return quantite; }
        public void setQuantite(int quantite) { this.quantite = quantite; }
        public String getUnite() { return unite; }
        public void setUnite(String unite) { this.unite = unite; }
        public int getMinimum() { return minimum; }
        public void setMinimum(int minimum) { this.minimum = minimum; }
    }

    /** Caractéristiques électriques : puissance (panneaux, onduleurs) et surface (panneaux). */
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "caracteristiques", propOrder = {"puissanceW", "surfaceM2"})
    public static class Caracteristiques {
        private int puissanceW;
        private Double surfaceM2;

        public int getPuissanceW() { return puissanceW; }
        public void setPuissanceW(int puissanceW) { this.puissanceW = puissanceW; }
        public Double getSurfaceM2() { return surfaceM2; }
        public void setSurfaceM2(Double surfaceM2) { this.surfaceM2 = surfaceM2; }
    }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
    public String getEntrepot() { return entrepot; }
    public void setEntrepot(String entrepot) { this.entrepot = entrepot; }
    public String getFournisseur() { return fournisseur; }
    public void setFournisseur(String fournisseur) { this.fournisseur = fournisseur; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    public double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(double prixUnitaire) { this.prixUnitaire = prixUnitaire; }
    public Stock getStock() { return stock; }
    public void setStock(Stock stock) { this.stock = stock; }
    public String getEmplacement() { return emplacement; }
    public void setEmplacement(String emplacement) { this.emplacement = emplacement; }
    public double getPoidsKg() { return poidsKg; }
    public void setPoidsKg(double poidsKg) { this.poidsKg = poidsKg; }
    public int getDelaiLivraisonJours() { return delaiLivraisonJours; }
    public void setDelaiLivraisonJours(int delaiLivraisonJours) { this.delaiLivraisonJours = delaiLivraisonJours; }
    public Caracteristiques getCaracteristiques() { return caracteristiques; }
    public void setCaracteristiques(Caracteristiques caracteristiques) { this.caracteristiques = caracteristiques; }

    /** Puissance en W, 0 si le composant n'en a pas. */
    public int puissanceW() {
        return caracteristiques == null ? 0 : caracteristiques.getPuissanceW();
    }
}
