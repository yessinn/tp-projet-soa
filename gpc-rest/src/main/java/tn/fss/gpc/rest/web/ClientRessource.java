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
import tn.fss.gpc.rest.model.Client;
import tn.fss.gpc.rest.model.Projet;

import java.net.URI;
import java.util.List;

/**
 * Ressource REST « clients ».
 *
 *  GET    /api/clients?q=sfax        liste (recherche nom, prénom, ville, email)   200
 *  GET    /api/clients/{id}          un client                                       200 | 404
 *  GET    /api/clients/{id}/projets  sous-ressource : ses projets                    200 | 404
 *  POST   /api/clients               création                                        201 + Location | 400 | 409
 *  PUT    /api/clients/{id}          remplacement                                    200 | 400 | 404 | 409
 *  DELETE /api/clients/{id}          suppression                                     204 | 404 | 409 (a des projets)
 */
@Path("/clients")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ClientRessource {

    @Context
    private UriInfo uriInfo;

    @GET
    public List<Client> lister(@QueryParam("q") String recherche) {
        return Services.CLIENTS.lister(recherche);
    }

    @GET
    @Path("/{id}")
    public Client trouver(@PathParam("id") long id) {
        return Services.CLIENTS.trouver(id);
    }

    @GET
    @Path("/{id}/projets")
    public List<Projet> projets(@PathParam("id") long id) {
        return Services.CLIENTS.projets(id);
    }

    @POST
    public Response creer(Client donnees) {
        Client c = Services.CLIENTS.creer(donnees);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(c.getId())).build();
        return Response.created(location).entity(c).build();
    }

    @PUT
    @Path("/{id}")
    public Client modifier(@PathParam("id") long id, Client donnees) {
        return Services.CLIENTS.modifier(id, donnees);
    }

    @DELETE
    @Path("/{id}")
    public Response supprimer(@PathParam("id") long id) {
        Services.CLIENTS.supprimer(id);
        return Response.noContent().build();
    }
}
