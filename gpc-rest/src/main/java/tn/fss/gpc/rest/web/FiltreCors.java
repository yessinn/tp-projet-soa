package tn.fss.gpc.rest.web;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

/**
 * Autorise l'interface web (servie sur un autre port, ex. http://localhost:5173) à appeler l'API.
 * Sans ces en-têtes CORS, le navigateur bloque les requêtes entre origines différentes.
 */
@Provider
public class FiltreCors implements ContainerResponseFilter {

    @Override
    public void filter(ContainerRequestContext req, ContainerResponseContext res) {
        res.getHeaders().putSingle("Access-Control-Allow-Origin", "*");
        res.getHeaders().putSingle("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        res.getHeaders().putSingle("Access-Control-Allow-Headers", "Content-Type, Accept");
        res.getHeaders().putSingle("Access-Control-Expose-Headers", "Location");
    }
}
