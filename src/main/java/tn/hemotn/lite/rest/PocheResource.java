package tn.hemotn.lite.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import tn.hemotn.lite.model.Poche;
import tn.hemotn.lite.service.PocheService;

import java.net.URI;
import java.util.List;
import java.util.Map;

/** Ressource REST /api/poches : CRUD complet en JSON. */
@Path("/poches")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PocheResource {

    private final PocheService service = new PocheService();

    /** GET /api/poches */
    @GET
    public List<Poche> lister() {
        return service.lister();
    }

    /** GET /api/poches/{id} */
    @GET
    @Path("/{id}")
    public Response trouver(@PathParam("id") Long id) {
        Poche p = service.trouver(id);
        if (p == null) {
            return introuvable(id);
        }
        return Response.ok(p).build();
    }

    /** POST /api/poches : 201 Created + adresse de la nouvelle poche (en-tête Location). */
    @POST
    public Response creer(Poche poche, @Context UriInfo uriInfo) {
        if (poche == null) {
            throw new IllegalArgumentException("Corps JSON manquant");
        }
        Poche creee = service.creer(poche);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(creee.getId())).build();
        return Response.created(location).entity(creee).build();
    }

    /** PUT /api/poches/{id} */
    @PUT
    @Path("/{id}")
    public Response modifier(@PathParam("id") Long id, Poche poche) {
        if (poche == null) {
            throw new IllegalArgumentException("Corps JSON manquant");
        }
        Poche modifiee = service.modifier(id, poche);
        if (modifiee == null) {
            return introuvable(id);
        }
        return Response.ok(modifiee).build();
    }

    /** DELETE /api/poches/{id} : 204 No Content si supprimée. */
    @DELETE
    @Path("/{id}")
    public Response supprimer(@PathParam("id") Long id) {
        if (!service.supprimer(id)) {
            return introuvable(id);
        }
        return Response.noContent().build();
    }

    private Response introuvable(Long id) {
        return Response.status(Response.Status.NOT_FOUND)
                .entity(Map.of("erreur", "Aucune poche avec l'id " + id))
                .build();
    }
}