package tn.footrent.client;

import com.fasterxml.jackson.databind.*;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;

public class RestClient {
    private final String base = System.getProperty("footrent.rest", "http://localhost:8080/footrent/api");
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build();
    private final ObjectMapper json = new ObjectMapper().enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);

    public JsonNode envoyer(String methode, String chemin, Object corps) throws Exception {
        var requete = HttpRequest.newBuilder(URI.create(base + chemin)).timeout(Duration.ofSeconds(8))
            .header("Accept", "application/json");
        if (corps != null) requete.header("Content-Type", "application/json");
        var contenu = corps == null ? HttpRequest.BodyPublishers.noBody()
            : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(corps));
        HttpResponse<String> reponse;
        try {
            reponse = client.send(requete.method(methode, contenu).build(), HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new IOException("Service REST indisponible ou délai dépassé.", e);
        }
        if (reponse.statusCode() == 204) return null;
        if (reponse.statusCode() >= 400) {
            String message = "Erreur REST HTTP " + reponse.statusCode();
            try { message = json.readTree(reponse.body()).path("message").asText(message); }
            catch (IOException ignore) { /* Tomcat peut répondre avec une page HTML. */ }
            throw new IOException(message);
        }
        return json.readTree(reponse.body());
    }
}