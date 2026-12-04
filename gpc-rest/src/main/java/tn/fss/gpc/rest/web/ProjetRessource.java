package tn.fss.gpc.rest.web;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.fss.gpc.rest.metier.ProjetRequete;
import tn.fss.gpc.rest.model.Projet;
import tn.fss.gpc.rest.soap.DevisJson;

import java.net.URI;
import java.util.List;

/**
 * Ressource REST « projets ».
 *
 *  GET    /api/projets?statut=DEVIS&clientId=3    200 | 400 (statut inconnu)
 *  GET    /api/projets/{id}                       200 | 404
 *  POST   /api/projets                            201 | 400 | 404 (client) | 409 (référence)
 *  PUT    /api/projets/{id}                       200 | 400 | 404 | 409 (statut sans devis)
 *  DELETE /api/projets/{id}                       204 | 404 | 409 (projet installé)
 *  POST   /api/projets/{id}/devis                 200 | 404 | 409 | 422 (SOAP Fault) | 503 (SOAP arrêté)
 *         -> appelle l'opération SOAP calculerDevis et enregistre le résultat dans le projet
 */
@Path("/projets")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProjetRessource {

    @Context
    private UriInfo uriInfo;

    @GET
    public List<Projet> lister(@QueryParam("statut") String statut, @QueryParam("clientId") Long clientId) {
        return Services.PROJETS.lister(statut, clientId);
    }

    @GET
    @Path("/{id}")
    public Projet trouver(@PathParam("id") long id) {
        return Services.PROJETS.trouver(id);
    }

    @POST
    public Response creer(ProjetRequete requete) {
        Projet p = Services.PROJETS.creer(requete);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(p.getId())).build();
        return Response.created(location).entity(p).build();
    }

    @PUT
    @Path("/{id}")
    public Projet modifier(@PathParam("id") long id, ProjetRequete requete) {
        return Services.PROJETS.modifier(id, requete);
    }

    @DELETE
    @Path("/{id}")
    public Response supprimer(@PathParam("id") long id) {
        Services.PROJETS.supprimer(id);
        return Response.noContent().build();
    }

    @POST
    @Path("/{id}/devis")
    public DevisJson calculerDevis(@PathParam("id") long id) {
        return Services.PROJETS.calculerDevis(id);
    }
}
