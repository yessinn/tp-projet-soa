package tn.fss.gpc.client;

import tn.fss.gpc.client.proxy.ComposantIntrouvableException;
import tn.fss.gpc.client.proxy.Composant;
import tn.fss.gpc.client.proxy.Devis;
import tn.fss.gpc.client.proxy.DevisService;
import tn.fss.gpc.client.proxy.DonneesInvalidesException;
import tn.fss.gpc.client.proxy.Financement;
import tn.fss.gpc.client.proxy.Installation;
import tn.fss.gpc.client.proxy.LigneDevis;
import tn.fss.gpc.client.proxy.Phase;

/**
 * Client console du service SOAP : consommation par le proxy généré (A3).
 * Le serveur doit tourner (mvn -pl gpc-soap exec:java).
 *
 * Lancement : mvn -pl gpc-soap-client exec:java
 */
public class ClientDevis {

    public static void main(String[] args) throws Exception {
        System.setOut(new java.io.PrintStream(new java.io.FileOutputStream(java.io.FileDescriptor.out), true, java.nio.charset.StandardCharsets.UTF_8));
        DevisService proxy = FabriqueProxy.creer();
        System.out.println("Service SOAP : " + FabriqueProxy.adresse());

        titre("1. getComposant(\"PV-450\")");
        Composant pv = proxy.getComposant("PV-450");
        System.out.printf("  %s - %s - %.3f TND - stock %d %s (entrepôt %s)%n", pv.getSku(), pv.getDesignation(),
                pv.getPrixUnitaire(), pv.getStock().getValue(), pv.getStock().getUnite(), pv.getEntrepot());

        titre("2. listerComposants(\"onduleur\")  (filtre XPath côté serveur)");
        for (Composant c : proxy.listerComposants("onduleur")) {
            System.out.printf("  %-8s %-28s %6d W  %8.3f TND%n", c.getSku(), c.getDesignation(),
                    c.getCaracteristiques().getPuissanceW(), c.getPrixUnitaire());
        }

        titre("3. calculerDevis : maison à Sfax, 4 800 kWh/an, toit 60 m², monophasé, PROSOL");
        Installation inst = new Installation();
        inst.setReferenceProjet("GPC-2026-001");
        inst.setConsommationAnnuelleKwh(4800);
        inst.setAugmentationPct(0);
        inst.setSurfaceToitM2(60);
        inst.setPhase(Phase.MONO);
        inst.setFinancement(Financement.PROSOL);
        Devis d = proxy.calculerDevis(inst);
        afficher(d);

        titre("4. SOAP Fault : toit de 5 m²");
        inst.setSurfaceToitM2(5);
        try {
            proxy.calculerDevis(inst);
        } catch (DonneesInvalidesException e) {
            System.out.println("  Fault reçue -> code " + e.getFaultInfo().getCode() + " : " + e.getFaultInfo().getMessage());
        }

        titre("5. SOAP Fault : composant inexistant");
        try {
            proxy.getComposant("XX-999");
        } catch (ComposantIntrouvableException e) {
            System.out.println("  Fault reçue -> code " + e.getFaultInfo().getCode() + " : " + e.getFaultInfo().getMessage());
        }
    }

    private static void afficher(Devis d) {
        System.out.printf("  Devis %s (projet %s) du %s, valable %d jours%n", d.getReference(), d.getReferenceProjet(),
                d.getDateEmission(), d.getValiditeJours());
        System.out.printf("  %.2f kWc, %d panneaux, production %.0f kWh/an (%.0f %% du besoin)%n",
                d.getPuissanceKwc(), d.getNombrePanneaux(), d.getProductionAnnuelleKwh(), d.getTauxCouverturePct());
        for (LigneDevis l : d.getLignes().getLigne()) {
            System.out.printf("    %-11s %-38s x%-3d %9.3f%n", l.getSku(), l.getDesignation(), l.getQuantite(), l.getTotal());
        }
        System.out.printf("  Total TTC %.3f TND, subvention %.0f, net à payer %.3f TND, acompte %.3f%n",
                d.getTotalTTC(), d.getSubventionProsol(), d.getNetAPayer(), d.getAcompte());
        System.out.printf("  Économie %.0f TND/an, retour sur investissement %.1f ans%n",
                d.getEconomieAnnuelle(), d.getRetourInvestissementAns());
    }

    private static void titre(String t) {
        System.out.println("\n=== " + t + " ===");
    }
}
