package tn.fss.gpc.rest.web;

import jakarta.ws.rs.ApplicationPath;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

/**
 * Configuration JAX-RS (Jersey) : toutes les ressources sont sous /api.
 * Adresse complète une fois déployé sur Tomcat : http://localhost:8080/gpc-rest/api/...
 */
@ApplicationPath("/api")
public class RestApplication extends ResourceConfig {

    public RestApplication() {
        packages("tn.fss.gpc.rest.web");   // ressources, filtres et mappers d'exceptions
        register(JacksonFeature.class);    // JSON <-> objets Java
    }
}
