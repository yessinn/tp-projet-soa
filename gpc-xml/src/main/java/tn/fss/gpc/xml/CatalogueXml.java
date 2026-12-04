package tn.fss.gpc.xml;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/**
 * Accès au catalogue GPC avec JAXP :
 *  1. validation XML / XSD (SchemaFactory + Validator) ;
 *  2. interrogation XPath (XPathFactory + XPathExpression).
 *
 * La classe est réutilisée par le service SOAP, qui valide le catalogue au démarrage
 * et répond à certaines opérations par des requêtes XPath.
 */
public class CatalogueXml {

    public static final String CATALOGUE = "/catalogue.xml";
    public static final String SCHEMA = "/catalogue.xsd";

    private final Document document;
    private final XPath xpath = XPathFactory.newInstance().newXPath();

    private CatalogueXml(Document document) {
        this.document = document;
    }

    /** Charge le catalogue fourni avec le module (classpath). */
    public static CatalogueXml charger() throws Exception {
        try (InputStream in = CatalogueXml.class.getResourceAsStream(CATALOGUE)) {
            return charger(in);
        }
    }

    public static CatalogueXml charger(InputStream in) throws Exception {
        DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
        f.setNamespaceAware(true);
        f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        DocumentBuilder builder = f.newDocumentBuilder();
        return new CatalogueXml(builder.parse(in));
    }

    // ------------------------------------------------------------------ Validation

    /** Résultat de la validation : liste vide = document valide. */
    public static List<String> valider(InputStream xml) throws Exception {
        URL xsd = CatalogueXml.class.getResource(SCHEMA);
        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        Schema schema = factory.newSchema(xsd);
        Validator validator = schema.newValidator();

        // On collecte toutes les erreurs au lieu de s'arrêter à la première
        List<String> erreurs = new ArrayList<>();
        validator.setErrorHandler(new ErrorHandler() {
            @Override public void warning(SAXParseException e) { erreurs.add(format("Avertissement", e)); }
            @Override public void error(SAXParseException e) { erreurs.add(format("Erreur", e)); }
            @Override public void fatalError(SAXParseException e) { erreurs.add(format("Erreur fatale", e)); }
        });
        validator.validate(new StreamSource(xml));
        return erreurs;
    }

    public static List<String> validerCatalogue() throws Exception {
        try (InputStream in = CatalogueXml.class.getResourceAsStream(CATALOGUE)) {
            return valider(in);
        }
    }

    private static String format(String niveau, SAXParseException e) {
        return niveau + " ligne " + e.getLineNumber() + " : " + e.getMessage();
    }

    // ------------------------------------------------------------------ XPath

    /** Évalue une expression XPath qui renvoie une liste de nœuds ; renvoie leur texte. */
    public List<String> requeteListe(String expression) throws XPathExpressionException {
        XPathExpression expr = xpath.compile(expression);
        NodeList nodes = (NodeList) expr.evaluate(document, XPathConstants.NODESET);
        List<String> res = new ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            res.add(nodes.item(i).getTextContent().trim());
        }
        return res;
    }

    /** Évalue une expression XPath qui renvoie un nombre (count, sum ...). */
    public double requeteNombre(String expression) throws XPathExpressionException {
        XPathExpression expr = xpath.compile(expression);
        return (Double) expr.evaluate(document, XPathConstants.NUMBER);
    }

    /** Évalue une expression XPath qui renvoie une chaîne. */
    public String requeteTexte(String expression) throws XPathExpressionException {
        XPathExpression expr = xpath.compile(expression);
        return ((String) expr.evaluate(document, XPathConstants.STRING)).trim();
    }

    /** SKU des composants d'une catégorie (utilisé par le service SOAP). */
    public List<String> skusParCategorie(String categorie) throws XPathExpressionException {
        return requeteListe("/catalogue/composants/composant[@categorie='" + echapper(categorie) + "']/@sku");
    }

    /** Évite qu'une valeur reçue d'un client casse l'expression XPath. */
    private static String echapper(String v) {
        return v == null ? "" : v.replaceAll("[^a-zA-Z0-9_-]", "");
    }
}
