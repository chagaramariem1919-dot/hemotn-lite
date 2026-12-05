package tn.hemotn.lite.rest;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import tn.hemotn.lite.model.Centre;
import tn.hemotn.lite.service.PocheService;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Ressource REST /api/stock/{centreId} : poches utilisables par groupe, avec alerte si < 3. */
@Path("/stock")
@Produces(MediaType.APPLICATION_JSON)
public class StockResource {

    private final PocheService service = new PocheService();

    @GET
    @Path("/{centreId}")
    public Response stock(@PathParam("centreId") Long centreId) {
        Centre centre = service.trouverCentre(centreId);
        if (centre == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(Map.of("erreur", "Aucun centre avec l'id " + centreId))
                    .build();
        }

        List<Map<String, Object>> groupes = new ArrayList<>();
        for (Map.Entry<String, Integer> e : service.stockParGroupe(centreId).entrySet()) {
            Map<String, Object> ligne = new LinkedHashMap<>();
            ligne.put("groupe", e.getKey());
            ligne.put("poches", e.getValue());
            ligne.put("alerte", service.enAlerte(e.getValue()));
            groupes.add(ligne);
        }

        Map<String, Object> resultat = new LinkedHashMap<>();
        resultat.put("centre", centre.getCode());
        resultat.put("ville", centre.getVille());
        resultat.put("seuil", PocheService.SEUIL_ALERTE);
        resultat.put("groupes", groupes);
        return Response.ok(resultat).build();
    }
}