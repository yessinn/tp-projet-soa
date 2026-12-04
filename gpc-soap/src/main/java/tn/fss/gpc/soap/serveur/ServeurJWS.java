package tn.fss.gpc.soap.serveur;

import jakarta.xml.ws.Endpoint;
import tn.fss.gpc.soap.catalogue.DepotCatalogue;
import tn.fss.gpc.soap.service.DevisService;
import tn.fss.gpc.xml.ConsoleUtf8;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Publication du service SOAP avec Endpoint (create + publish) (serveur HTTP intégré au JDK, sans Tomcat).
 *
 *   Service : http://localhost:8081/gpc/DevisService
 *   Contrat : http://localhost:8081/gpc/DevisService?wsdl
 *   Schéma  : http://localhost:8081/gpc/DevisService?xsd=1
 *
 * Lancement : mvn -pl gpc-soap exec:java
 * Adresse modifiable : -Dsoap.url=http://0.0.0.0:8081/gpc/DevisService
 */
public class ServeurJWS {

    public static final String URL_PAR_DEFAUT = "http://localhost:8081/gpc/DevisService";

    public static void main(String[] args) {
        ConsoleUtf8.activer();
        String url = System.getProperty("soap.url", URL_PAR_DEFAUT);

        DepotCatalogue catalogue = new DepotCatalogue(); // valide catalogue.xml avec le XSD puis le charge avec JAXB
        Endpoint endpoint = Endpoint.create(new DevisService(catalogue));

        // Les requêtes sont traitées par un pool de threads dont le chargeur de classes est celui de l'application :
        // sinon, lancé par Maven (exec:java), JAXB ne trouve pas son implémentation en construisant une SOAP Fault.
        ClassLoader cl = ServeurJWS.class.getClassLoader();
        ExecutorService pool = Executors.newFixedThreadPool(8, tache -> {
            Thread t = new Thread(tache, "soap-gpc");
            t.setContextClassLoader(cl);
            return t;
        });
        endpoint.setExecutor(pool);
        endpoint.publish(url);

        System.out.println("=====================================================");
        System.out.println(" Service SOAP GPC DevisService publié");
        System.out.println(" Catalogue : " + catalogue.taille() + " composants (mis à jour le " + catalogue.dateMiseAJour() + ")");
        System.out.println(" Adresse   : " + url);
        System.out.println(" WSDL      : " + url + "?wsdl");
        System.out.println(" XSD       : " + url + "?xsd=1");
        System.out.println(" Ctrl+C pour arrêter");
        System.out.println("=====================================================");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            endpoint.stop();
            pool.shutdown();
        }));
    }
}
