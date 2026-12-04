package tn.fss.gpc.rest.soap;

import tn.fss.gpc.client.proxy.Devis;
import tn.fss.gpc.client.proxy.LigneDevis;

import java.util.ArrayList;
import java.util.List;

/**
 * Le devis reçu en XML (SOAP), converti en objet simple pour être renvoyé en JSON (REST).
 * C'est ici que se voit l'interopérabilité : même donnée, deux formats, deux styles de service.
 */
public class DevisJson {

    public record Ligne(String sku, String designation, int quantite, double prixUnitaire, double total) {
    }

    public String reference;
    public String referenceProjet;
    public String dateEmission;
    public int validiteJours;
    public String phase;
    public String financement;
    public double besoinAnnuelKwh;
    public double puissanceKwc;
    public int nombrePanneaux;
    public double productionAnnuelleKwh;
    public double tauxCouverturePct;
    public List<Ligne> lignes = new ArrayList<>();
    public double totalMateriel;
    public double mainOeuvre;
    public double fraisAdministratifs;
    public double totalHT;
    public double tauxTvaPct;
    public double montantTva;
    public double totalTTC;
    public double subventionProsol;
    public double netAPayer;
    public double acomptePct;
    public double acompte;
    public double economieAnnuelle;
    public double retourInvestissementAns;
    public List<String> explications = new ArrayList<>();

    public static DevisJson depuis(Devis d) {
        DevisJson j = new DevisJson();
        j.reference = d.getReference();
        j.referenceProjet = d.getReferenceProjet();
        j.dateEmission = d.getDateEmission();
        j.validiteJours = d.getValiditeJours();
        j.phase = d.getPhase() == null ? null : d.getPhase().value();
        j.financement = d.getFinancement() == null ? null : d.getFinancement().value();
        j.besoinAnnuelKwh = d.getBesoinAnnuelKwh();
        j.puissanceKwc = d.getPuissanceKwc();
        j.nombrePanneaux = d.getNombrePanneaux();
        j.productionAnnuelleKwh = d.getProductionAnnuelleKwh();
        j.tauxCouverturePct = d.getTauxCouverturePct();
        if (d.getLignes() != null) {
            for (LigneDevis l : d.getLignes().getLigne()) {
                j.lignes.add(new Ligne(l.getSku(), l.getDesignation(), l.getQuantite(), l.getPrixUnitaire(), l.getTotal()));
            }
        }
        j.totalMateriel = d.getTotalMateriel();
        j.mainOeuvre = d.getMainOeuvre();
        j.fraisAdministratifs = d.getFraisAdministratifs();
        j.totalHT = d.getTotalHT();
        j.tauxTvaPct = d.getTauxTvaPct();
        j.montantTva = d.getMontantTva();
        j.totalTTC = d.getTotalTTC();
        j.subventionProsol = d.getSubventionProsol();
        j.netAPayer = d.getNetAPayer();
        j.acomptePct = d.getAcomptePct();
        j.acompte = d.getAcompte();
        j.economieAnnuelle = d.getEconomieAnnuelle();
        j.retourInvestissementAns = d.getRetourInvestissementAns();
        if (d.getExplications() != null) {
            j.explications.addAll(d.getExplications().getExplication());
        }
        return j;
    }
}
