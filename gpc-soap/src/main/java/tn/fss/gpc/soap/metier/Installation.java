package tn.fss.gpc.soap.metier;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

/**
 * Objet métier reçu par l'opération calculerDevis : la demande d'installation d'un client.
 * JAXB le convertit depuis le XML de la requête SOAP.
 */
@XmlRootElement(name = "installation")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "installation", propOrder = {"referenceProjet", "consommationAnnuelleKwh", "augmentationPct",
        "surfaceToitM2", "phase", "financement"})
public class Installation {

    /** Référence du projet côté client (optionnelle), reprise dans le devis. */
    private String referenceProjet;

    /** Consommation électrique sur 12 mois (factures STEG), en kWh. */
    @XmlElement(required = true)
    private double consommationAnnuelleKwh;

    /** Hausse de consommation prévue (climatiseur, véhicule électrique ...), en %. */
    private double augmentationPct;

    /** Surface totale du toit, en m² (60 % est utilisable pour les panneaux). */
    @XmlElement(required = true)
    private double surfaceToitM2;

    @XmlElement(required = true)
    private Phase phase;

    @XmlElement(required = true)
    private Financement financement;

    public Installation() {
    }

    public Installation(double consommationAnnuelleKwh, double surfaceToitM2, Phase phase, Financement financement) {
        this.consommationAnnuelleKwh = consommationAnnuelleKwh;
        this.surfaceToitM2 = surfaceToitM2;
        this.phase = phase;
        this.financement = financement;
    }

    public String getReferenceProjet() { return referenceProjet; }
    public void setReferenceProjet(String referenceProjet) { this.referenceProjet = referenceProjet; }
    public double getConsommationAnnuelleKwh() { return consommationAnnuelleKwh; }
    public void setConsommationAnnuelleKwh(double v) { this.consommationAnnuelleKwh = v; }
    public double getAugmentationPct() { return augmentationPct; }
    public void setAugmentationPct(double augmentationPct) { this.augmentationPct = augmentationPct; }
    public double getSurfaceToitM2() { return surfaceToitM2; }
    public void setSurfaceToitM2(double surfaceToitM2) { this.surfaceToitM2 = surfaceToitM2; }
    public Phase getPhase() { return phase; }
    public void setPhase(Phase phase) { this.phase = phase; }
    public Financement getFinancement() { return financement; }
    public void setFinancement(Financement financement) { this.financement = financement; }
}
