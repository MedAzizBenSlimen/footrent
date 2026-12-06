package tn.footrent.rest;

import jakarta.ws.rs.ApplicationPath;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;

@ApplicationPath("/api")
public class Api extends ResourceConfig {
    public Api() {
        register(Terrains.class);
        register(Reservations.class);
        register(Erreurs.class);
        register(JacksonFeature.class);
    }
}