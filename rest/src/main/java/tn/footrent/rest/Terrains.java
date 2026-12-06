package tn.footrent.rest;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import tn.footrent.metier.FootRentService;
import tn.footrent.modele.Terrain;
import java.util.List;

@Path("/terrains")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class Terrains {
    private static final FootRentService SERVICE = new FootRentService();

    @GET
    public List<Terrain> lister() { return SERVICE.terrains(); }

    @GET @Path("/{id}")
    public Terrain lire(@PathParam("id") long id) { return SERVICE.terrain(id); }

    @POST
    public Response creer(Terrain saisie, @Context UriInfo uri) {
        Terrain resultat = SERVICE.enregistrerTerrain(0, saisie);
        return Response.created(uri.getAbsolutePathBuilder().path(Long.toString(resultat.id())).build())
                       .entity(resultat).build();
    }

    @PUT @Path("/{id}")
    public Terrain modifier(@PathParam("id") long id, Terrain saisie) {
        if (id <= 0) throw new NotFoundException("Identifiant introuvable.");
        return SERVICE.enregistrerTerrain(id, saisie);
    }

    @DELETE @Path("/{id}")
    public Response supprimer(@PathParam("id") long id) {
        SERVICE.supprimerTerrain(id);
        return Response.noContent().build();
    }
}