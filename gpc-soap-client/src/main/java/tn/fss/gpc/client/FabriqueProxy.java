package tn.fss.gpc.client;

import jakarta.xml.ws.BindingProvider;
import tn.fss.gpc.client.proxy.DevisService;
import tn.fss.gpc.client.proxy.DevisService_Service;

import java.net.URL;
import java.util.Map;

/**
 * Crée le proxy (stub) côté client. Le proxy a la même interface que le service distant :
 * un appel Java devient une requête SOAP HTTP, la réponse XML redevient un objet Java (JAXB).
 *
 * L'adresse du service se règle par -Dsoap.url=... ou la variable d'environnement SOAP_URL.
 */
public final class FabriqueProxy {

    public static final String URL_PAR_DEFAUT = "http://localhost:8081/gpc/DevisService";

    private FabriqueProxy() {
    }

    public static String adresse() {
        String v = System.getProperty("soap.url");
        if (v == null || v.isBlank()) {
            v = System.getenv("SOAP_URL");
        }
        return v == null || v.isBlank() ? URL_PAR_DEFAUT : v;
    }

    public static DevisService creer() {
        return creer(adresse());
    }

    public static DevisService creer(String adresse) {
        // Le WSDL est lu depuis le JAR (copie locale) : la création du proxy n'appelle pas le serveur.
        URL wsdl = FabriqueProxy.class.getResource("/wsdl/DevisService.wsdl");
        DevisService port = new DevisService_Service(wsdl).getDevisServicePort();
        Map<String, Object> ctx = ((BindingProvider) port).getRequestContext();
        ctx.put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, adresse);
        // Délais courts : l'interface affiche vite « service SOAP indisponible »
        ctx.put("com.sun.xml.ws.connect.timeout", 3000);
        ctx.put("com.sun.xml.ws.request.timeout", 10000);
        return port;
    }
}
