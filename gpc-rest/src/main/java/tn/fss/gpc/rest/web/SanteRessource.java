package tn.fss.gpc.rest.web;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import tn.fss.gpc.client.FabriqueProxy;
import tn.fss.gpc.rest.dao.JpaUtil;

import java.util.LinkedHashMap;
import java.util.Map;

/** GET /api/sante : état des trois couches (REST, base MySQL, service SOAP) pour l'interface. */
@Path("/sante")
@Produces(MediaType.APPLICATION_JSON)
public class SanteRessource {

    @GET
    public Map<String, Object> sante() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("rest", true);
        boolean db;
        try {
            db = JpaUtil.lire(em -> em.createNativeQuery("SELECT 1").getSingleResult() != null);
        } catch (Exception e) {
            db = false;
        }
        m.put("baseDeDonnees", db);
        m.put("soap", Services.SOAP.disponible());
        m.put("soapUrl", FabriqueProxy.adresse());
        return m;
    }
}
