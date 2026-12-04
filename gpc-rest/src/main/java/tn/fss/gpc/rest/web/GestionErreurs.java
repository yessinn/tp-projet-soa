package tn.fss.gpc.rest.web;

import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import tn.fss.gpc.rest.metier.ErreurApi;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Transforme toute exception en réponse JSON avec le bon code HTTP :
 *  ErreurApi (couche métier) -> son code (400, 404, 409, 422, 503) ;
 *  contrainte MySQL violée   -> 409 ; base injoignable -> 503 ;
 *  erreurs JAX-RS (404 chemin inconnu, 405, 415 ...) -> leur code ; le reste -> 500.
 */
@Provider
public class GestionErreurs implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(GestionErreurs.class.getName());

    @Override
    public Response toResponse(Throwable e) {
        if (e instanceof ErreurApi a) {
            return json(a.getStatut(), a.getCode(), a.getMessage(), a.getDetails());
        }
        if (e instanceof WebApplicationException w) {
            int s = w.getResponse().getStatus();
            return json(s, "HTTP_" + s, w.getMessage(), List.of());
        }
        Throwable cause = racine(e);
        if (e instanceof PersistenceException || cause instanceof java.sql.SQLException) {
            String nom = cause.getClass().getName();
            if (nom.contains("Constraint") || nom.contains("Integrity")) {
                return json(409, "CONTRAINTE_BASE", "La base de données a refusé l'opération : " + cause.getMessage(), List.of());
            }
            if (nom.contains("Communications") || nom.contains("Connect") || nom.contains("Access denied")
                    || String.valueOf(cause.getMessage()).contains("Access denied")) {
                return json(503, "BASE_INDISPONIBLE",
                        "La base MySQL est injoignable. Vérifiez que MySQL tourne et que gpc_solar existe.", List.of(cause.getMessage()));
            }
        }
        LOG.log(Level.SEVERE, "Erreur inattendue", e);
        return json(500, "ERREUR_INTERNE", "Erreur interne du serveur : " + cause.getMessage(), List.of());
    }

    private static Throwable racine(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null && t.getCause() != t) {
            t = t.getCause();
        }
        return t;
    }

    private static Response json(int statut, String code, String message, List<String> details) {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("statut", statut);
        corps.put("erreur", code);
        corps.put("message", message);
        corps.put("details", details);
        return Response.status(statut).type(MediaType.APPLICATION_JSON).entity(corps).build();
    }
}
