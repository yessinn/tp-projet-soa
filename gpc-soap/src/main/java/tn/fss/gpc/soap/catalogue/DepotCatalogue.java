package tn.fss.gpc.soap.catalogue;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Unmarshaller;
import tn.fss.gpc.soap.metier.Composant;
import tn.fss.gpc.xml.CatalogueXml;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Charge le catalogue au démarrage du service :
 *  1. validation XSD (JAXP, module gpc-xml) : le service refuse de démarrer sur un catalogue invalide ;
 *  2. désérialisation XML -> objets Java avec JAXB (Unmarshaller) ;
 *  3. index par SKU ; le filtre par catégorie utilise une requête XPath.
 */
public class DepotCatalogue {

    private final Map<String, Composant> parSku = new LinkedHashMap<>();
    private final CatalogueXml xml;
    private final Catalogue catalogue;

    public DepotCatalogue() {
        try {
            List<String> erreurs = CatalogueXml.validerCatalogue();
            if (!erreurs.isEmpty()) {
                throw new IllegalStateException("catalogue.xml ne respecte pas catalogue.xsd : " + erreurs);
            }
            JAXBContext ctx = JAXBContext.newInstance(Catalogue.class);
            Unmarshaller u = ctx.createUnmarshaller();
            try (InputStream in = CatalogueXml.class.getResourceAsStream(CatalogueXml.CATALOGUE)) {
                catalogue = (Catalogue) u.unmarshal(in);
            }
            catalogue.getComposants().forEach(c -> parSku.put(c.getSku(), c));
            xml = CatalogueXml.charger();
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Impossible de charger le catalogue", e);
        }
    }

    public Optional<Composant> trouver(String sku) {
        return Optional.ofNullable(sku == null ? null : parSku.get(sku.trim().toUpperCase()));
    }

    /** Composant obligatoire pour le dimensionnement (erreur de configuration s'il manque). */
    public Composant exiger(String sku) {
        return trouver(sku).orElseThrow(() -> new IllegalStateException("Composant absent du catalogue : " + sku));
    }

    public List<Composant> tous() {
        return new ArrayList<>(parSku.values());
    }

    /** Filtre par catégorie avec XPath : /catalogue/composants/composant[@categorie='...']/@sku */
    public List<Composant> parCategorie(String categorie) {
        try {
            List<Composant> res = new ArrayList<>();
            for (String sku : xml.skusParCategorie(categorie)) {
                res.add(parSku.get(sku));
            }
            return res;
        } catch (Exception e) {
            throw new IllegalStateException("Requête XPath impossible", e);
        }
    }

    public int taille() {
        return parSku.size();
    }

    public String dateMiseAJour() {
        return catalogue.getDateMiseAJour();
    }
}
