package tn.fss.gpc.rest.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Entité JPA : un article en stock dans les entrepôts GPC (W1 lourd, W2 petit matériel). Table « composant ». */
@Entity
@Table(name = "composant")
public class Composant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String sku;

    @Column(nullable = false, length = 120)
    private String designation;

    @Column(nullable = false, length = 80)
    private String marque;

    @Column(nullable = false, length = 20)
    private String categorie;

    @Column(nullable = false, length = 2)
    private String entrepot;

    @Column(name = "prix_unitaire", nullable = false)
    private Double prixUnitaire;

    @Column(nullable = false)
    private Integer stock;

    @Column(name = "stock_minimum", nullable = false)
    private Integer stockMinimum;

    /** Champ calculé exposé en JSON : le stock est sous le seuil minimum. */
    public boolean isStockBas() {
        return stock != null && stockMinimum != null && stock < stockMinimum;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
    public String getEntrepot() { return entrepot; }
    public void setEntrepot(String entrepot) { this.entrepot = entrepot; }
    public Double getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(Double prixUnitaire) { this.prixUnitaire = prixUnitaire; }
    public Integer getStock() { return stock; }
    public void setStock(Integer stock) { this.stock = stock; }
    public Integer getStockMinimum() { return stockMinimum; }
    public void setStockMinimum(Integer stockMinimum) { this.stockMinimum = stockMinimum; }
}
