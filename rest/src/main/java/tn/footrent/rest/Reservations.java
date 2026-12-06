package tn.footrent.rest;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import tn.footrent.metier.FootRentService;
import tn.footrent.modele.Reservation;
import java.util.List;

@Path("/reservations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class Reservations {
    private static final FootRentService SERVICE = new FootRentService();

    @GET
    public List<Reservation> lister() { return SERVICE.reservations(); }

    @GET @Path("/{id}")
    public Reservation lire(@PathParam("id") long id) { return SERVICE.reservation(id); }

    @POST
    public Response creer(Reservation saisie, @Context UriInfo uri) {
        Reservation resultat = SERVICE.enregistrerReservation(0, saisie);
        return Response.created(uri.getAbsolutePathBuilder().path(Long.toString(resultat.id())).build())
                       .entity(resultat).build();
    }

    @PUT @Path("/{id}")
    public Reservation modifier(@PathParam("id") long id, Reservation saisie) {
        if (id <= 0) throw new NotFoundException("Identifiant introuvable.");
        return SERVICE.enregistrerReservation(id, saisie);
    }

    @DELETE @Path("/{id}")
    public Response supprimer(@PathParam("id") long id) {
        SERVICE.supprimerReservation(id);
        return Response.noContent().build();
    }
}