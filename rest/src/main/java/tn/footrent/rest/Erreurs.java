package tn.footrent.rest;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.*;
import jakarta.ws.rs.ext.*;
import tn.footrent.metier.Erreur;
import java.util.Map;
import java.util.logging.*;

@Provider
public class Erreurs implements ExceptionMapper<Exception> {
    @Override
    public Response toResponse(Exception e) {
        int statut;
        String message;
        if (e instanceof Erreur erreur) {
            statut = erreur.statut();
            message = erreur.getMessage();
        } else if (e instanceof WebApplicationException web) {
            statut = web.getResponse().getStatus();
            message = statut == 400 ? "Requête invalide." : web.getMessage();
        } else {
            Logger.getLogger(Erreurs.class.getName()).log(Level.SEVERE, "Erreur REST", e);
            statut = 500;
            message = "Erreur interne.";
        }
        return Response.status(statut).type(MediaType.APPLICATION_JSON).entity(Map.of("message", message)).build();
    }
}