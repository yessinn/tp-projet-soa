package tn.fss.gpc.soap.metier;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

import java.util.ArrayList;
import java.util.List;

/**
 * Objet métier renvoyé par calculerDevis : le kit dimensionné, son prix et la rentabilité.
 * JAXB le convertit en XML dans la réponse SOAP (voir le XSD généré, type "devis").
 */
@XmlRootElement(name = "devis")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "devis", propOrder = {"reference", "referenceProjet", "dateEmission", "validiteJours",
        "phase", "financement", "besoinAnnuelKwh", "puissanceKwc", "nombrePanneaux", "productionAnnuelleKwh",
        "tauxCouverturePct", "lignes", "totalMateriel", "mainOeuvre", "fraisAdministratifs", "totalHT",
        "tauxTvaPct", "montantTva", "totalTTC", "subventionProsol", "netAPayer", "acomptePct", "acompte",
        "economieAnnuelle", "retourInvestissementAns", "explications"})
public class Devis {

    private String reference;
    private String referenceProjet;
    private String dateEmission;
    private int validiteJours;
    private Phase phase;
    private Financement financement;

    // --- dimensionnement
    private double besoinAnnuelKwh;
    private double puissanceKwc;
    private int nombrePanneaux;
    private double productionAnnuelleKwh;
    private double tauxCouverturePct;

    // --- chiffrage (TND)
    @XmlElementWrapper(name = "lignes")
    @XmlElement(name = "ligne")
    private List<LigneDevis> lignes = new ArrayList<>();
    private double totalMateriel;
    private double mainOeuvre;
    private double fraisAdministratifs;
    private double totalHT;
    private double tauxTvaPct;
    private double montantTva;
    private double totalTTC;
    private double subventionProsol;
    private double netAPayer;
    private double acomptePct;
    private double acompte;

    // --- rentabilité
    private double economieAnnuelle;
    private double retourInvestissementAns;

    @XmlElementWrapper(name = "explications")
    @XmlElement(name = "explication")
    private List<String> explications = new ArrayList<>();

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public String getReferenceProjet() { return referenceProjet; }
    public void setReferenceProjet(String referenceProjet) { this.referenceProjet = referenceProjet; }
    public String getDateEmission() { return dateEmission; }
    public void setDateEmission(String dateEmission) { this.dateEmission = dateEmission; }
    public int getValiditeJours() { return validiteJours; }
    public void setValiditeJours(int validiteJours) { this.validiteJours = validiteJours; }
    public Phase getPhase() { return phase; }
    public void setPhase(Phase phase) { this.phase = phase; }
    public Financement getFinancement() { return financement; }
    public void setFinancement(Financement financement) { this.financement = financement; }
    public double getBesoinAnnuelKwh() { return besoinAnnuelKwh; }
    public void setBesoinAnnuelKwh(double v) { this.besoinAnnuelKwh = v; }
    public double getPuissanceKwc() { return puissanceKwc; }
    public void setPuissanceKwc(double puissanceKwc) { this.puissanceKwc = puissanceKwc; }
    public int getNombrePanneaux() { return nombrePanneaux; }
    public void setNombrePanneaux(int nombrePanneaux) { this.nombrePanneaux = nombrePanneaux; }
    public double getProductionAnnuelleKwh() { return productionAnnuelleKwh; }
    public void setProductionAnnuelleKwh(double v) { this.productionAnnuelleKwh = v; }
    public double getTauxCouverturePct() { return tauxCouverturePct; }
    public void setTauxCouverturePct(double v) { this.tauxCouverturePct = v; }
    public List<LigneDevis> getLignes() { return lignes; }
    public void setLignes(List<LigneDevis> lignes) { this.lignes = lignes; }
    public double getTotalMateriel() { return totalMateriel; }
    public void setTotalMateriel(double totalMateriel) { this.totalMateriel = totalMateriel; }
    public double getMainOeuvre() { return mainOeuvre; }
    public void setMainOeuvre(double mainOeuvre) { this.mainOeuvre = mainOeuvre; }
    public double getFraisAdministratifs() { return fraisAdministratifs; }
    public void setFraisAdministratifs(double v) { this.fraisAdministratifs = v; }
    public double getTotalHT() { return totalHT; }
    public void setTotalHT(double totalHT) { this.totalHT = totalHT; }
    public double getTauxTvaPct() { return tauxTvaPct; }
    public void setTauxTvaPct(double tauxTvaPct) { this.tauxTvaPct = tauxTvaPct; }
    public double getMontantTva() { return montantTva; }
    public void setMontantTva(double montantTva) { this.montantTva = montantTva; }
    public double getTotalTTC() { return totalTTC; }
    public void setTotalTTC(double totalTTC) { this.totalTTC = totalTTC; }
    public double getSubventionProsol() { return subventionProsol; }
    public void setSubventionProsol(double subventionProsol) { this.subventionProsol = subventionProsol; }
    public double getNetAPayer() { return netAPayer; }
    public void setNetAPayer(double netAPayer) { this.netAPayer = netAPayer; }
    public double getAcomptePct() { return acomptePct; }
    public void setAcomptePct(double acomptePct) { this.acomptePct = acomptePct; }
    public double getAcompte() { return acompte; }
    public void setAcompte(double acompte) { this.acompte = acompte; }
    public double getEconomieAnnuelle() { return economieAnnuelle; }
    public void setEconomieAnnuelle(double economieAnnuelle) { this.economieAnnuelle = economieAnnuelle; }
    public double getRetourInvestissementAns() { return retourInvestissementAns; }
    public void setRetourInvestissementAns(double v) { this.retourInvestissementAns = v; }
    public List<String> getExplications() { return explications; }
    public void setExplications(List<String> explications) { this.explications = explications; }
}
