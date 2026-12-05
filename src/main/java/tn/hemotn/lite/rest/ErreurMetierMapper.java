package tn.hemotn.lite.rest;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

/**
 * Toute IllegalArgumentException lancée par PocheService (groupe invalide, volume hors limites...)
 * devient une réponse HTTP 400 avec un message JSON : {"erreur": "..."}.
 */
@Provider
public class ErreurMetierMapper implements ExceptionMapper<IllegalArgumentException> {

    @Override
    public Response toResponse(IllegalArgumentException e) {
        return Response.status(Response.Status.BAD_REQUEST)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of("erreur", e.getMessage()))
                .build();
    }
}