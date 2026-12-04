package tn.fss.gpc.xml;

import java.io.InputStream;
import java.util.List;

/**
 * Démonstration de la partie XML (A1) :
 *  1. validation du catalogue GPC avec son schéma XSD ;
 *  2. validation d'un catalogue volontairement faux, pour montrer les erreurs détectées ;
 *  3. requêtes XPath sur le catalogue.
 *
 * Lancement : mvn -pl gpc-xml exec:java
 */
public class MainXml {

    public static void main(String[] args) throws Exception {
        ConsoleUtf8.activer();
        titre("1. Validation de catalogue.xml avec catalogue.xsd");
        afficherValidation(CatalogueXml.validerCatalogue());

        titre("2. Validation de catalogue-invalide.xml (erreurs volontaires)");
        try (InputStream in = MainXml.class.getResourceAsStream("/catalogue-invalide.xml")) {
            afficherValidation(CatalogueXml.valider(in));
        }

        titre("3. Requêtes XPath sur le catalogue");
        CatalogueXml c = CatalogueXml.charger();

        requete(c, "Désignation de tous les panneaux",
                "/catalogue/composants/composant[@categorie='panneau']/designation");
        requete(c, "SKU des onduleurs de plus de 4 kW",
                "/catalogue/composants/composant[@categorie='onduleur'][caracteristiques/puissanceW > 4000]/@sku");
        requete(c, "Composants sous leur stock minimum : alerte réapprovisionnement",
                "/catalogue/composants/composant[stock < stock/@minimum]/designation");
        requete(c, "Composants rangés dans l'entrepôt W1 (matériel lourd)",
                "/catalogue/composants/composant[@entrepot='W1']/designation");
        requete(c, "Composants fournis par un fournisseur de Sfax (jointure par attribut)",
                "/catalogue/composants/composant[@fournisseur = /catalogue/fournisseurs/fournisseur[ville='Sfax']/@code]/@sku");
        requete(c, "Composant le plus cher",
                "/catalogue/composants/composant[not(prixUnitaire < /catalogue/composants/composant/prixUnitaire)]/designation");

        nombre(c, "Nombre total de composants", "count(/catalogue/composants/composant)");
        nombre(c, "Nombre total de panneaux en stock",
                "sum(/catalogue/composants/composant[@categorie='panneau']/stock)");
        nombre(c, "Prix moyen d'un disjoncteur (TND)",
                "sum(//composant[@categorie='disjoncteur']/prixUnitaire) div count(//composant[@categorie='disjoncteur'])");
        texte(c, "Email du fournisseur des onduleurs",
                "/catalogue/fournisseurs/fournisseur[@code = /catalogue/composants/composant[@sku='INV-5.0']/@fournisseur]/email");
    }

    private static void afficherValidation(List<String> erreurs) {
        if (erreurs.isEmpty()) {
            System.out.println("  [OK] Document valide");
        } else {
            System.out.println("  [ERREUR] Document invalide (" + erreurs.size() + " erreur(s)) :");
            erreurs.forEach(e -> System.out.println("    - " + e));
        }
    }

    private static void requete(CatalogueXml c, String libelle, String xpath) throws Exception {
        System.out.println("\n* " + libelle + "\n  XPath : " + xpath);
        c.requeteListe(xpath).forEach(r -> System.out.println("    => " + r));
    }

    private static void nombre(CatalogueXml c, String libelle, String xpath) throws Exception {
        System.out.println("\n* " + libelle + "\n  XPath : " + xpath);
        double v = c.requeteNombre(xpath);
        System.out.println("    => " + (v == Math.rint(v) ? String.valueOf((long) v) : String.format("%.2f", v)));
    }

    private static void texte(CatalogueXml c, String libelle, String xpath) throws Exception {
        System.out.println("\n* " + libelle + "\n  XPath : " + xpath);
        System.out.println("    => " + c.requeteTexte(xpath));
    }

    private static void titre(String t) {
        System.out.println("\n========== " + t + " ==========");
    }
}
