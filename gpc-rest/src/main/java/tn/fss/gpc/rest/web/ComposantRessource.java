package tn.fss.gpc.rest.web;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.DefaultValue;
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
import tn.fss.gpc.rest.model.Composant;

import java.net.URI;
import java.util.List;

/**
 * Ressource REST « composants » (stock des entrepôts).
 *
 *  GET    /api/composants?categorie=panneau&entrepot=W1&stockBas=true   200
 *  GET    /api/composants/{id}                                          200 | 404
 *  POST   /api/composants                                               201 | 400 | 409 (SKU en double)
 *  PUT    /api/composants/{id}                                          200 | 400 | 404 | 409
 *  DELETE /api/composants/{id}                                          204 | 404
 */
@Path("/composants")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ComposantRessource {

    @Context
    private UriInfo uriInfo;

    @GET
    public List<Composant> lister(@QueryParam("categorie") String categorie,
                                  @QueryParam("entrepot") String entrepot,
                                  @QueryParam("stockBas") @DefaultValue("false") boolean stockBas) {
        return Services.COMPOSANTS.lister(categorie, entrepot, stockBas);
    }

    @GET
    @Path("/{id}")
    public Composant trouver(@PathParam("id") long id) {
        return Services.COMPOSANTS.trouver(id);
    }

    @POST
    public Response creer(Composant donnees) {
        Composant c = Services.COMPOSANTS.creer(donnees);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(c.getId())).build();
        return Response.created(location).entity(c).build();
    }

    @PUT
    @Path("/{id}")
    public Composant modifier(@PathParam("id") long id, Composant donnees) {
        return Services.COMPOSANTS.modifier(id, donnees);
    }

    @DELETE
    @Path("/{id}")
    public Response supprimer(@PathParam("id") long id) {
        Services.COMPOSANTS.supprimer(id);
        return Response.noContent().build();
    }
}
