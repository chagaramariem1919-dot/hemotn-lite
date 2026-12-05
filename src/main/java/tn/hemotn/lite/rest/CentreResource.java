package tn.hemotn.lite.rest;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import tn.hemotn.lite.model.Centre;
import tn.hemotn.lite.service.PocheService;

import java.util.List;

/** Ressource REST /api/centres : lecture seule. */
@Path("/centres")
@Produces(MediaType.APPLICATION_JSON)
public class CentreResource {

    private final PocheService service = new PocheService();

    @GET
    public List<Centre> lister() {
        return service.listerCentres();
    }
}