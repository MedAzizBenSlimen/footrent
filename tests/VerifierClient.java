import tn.footrent.client.CatalogueXml;
import tn.footrent.client.SoapClient;
import java.nio.file.*;
import java.util.List;
import org.xml.sax.SAXException;

// Test XML et appels distants par le même proxy que JavaFX.
class VerifierClient {
    private static void verifier(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        var repertoire = Path.of("client/src/main/resources/xml");
        var catalogue = new CatalogueXml();
        byte[] valide = Files.readAllBytes(repertoire.resolve("terrains.xml"));
        catalogue.valider(valide);
        try {
            catalogue.valider(Files.readAllBytes(repertoire.resolve("terrains-invalides.xml")));
            throw new AssertionError("Le prix négatif a été accepté.");
        } catch (SAXException attendu) {
            System.out.println("OK validation et rejet XSD");
        }
        verifier(catalogue.chercher(valide, 0).equals(List.of("Alpha Arena", "Sfax Seven", "Oasis Foot")), "XPath noms");
        verifier(catalogue.chercher(valide, 1).equals(List.of("Alpha Arena", "Sfax Seven")), "XPath actifs");
        verifier(catalogue.chercher(valide, 2).equals(List.of("Alpha Arena", "Oasis Foot")), "XPath 5v5");
        verifier(catalogue.chercher(valide, 3).equals(List.of("Alpha Arena", "Oasis Foot")), "XPath prix");
        System.out.println("OK quatre requêtes XPath");
        var soap = new SoapClient();
        verifier(soap.devis(1, 2).getPrixTotal().intValueExact() == 80, "Devis proxy");
        verifier(!soap.disponible(1, "2027-01-15", "18:00", 2), "Créneau occupé");
        verifier(soap.disponible(1, "2027-01-15", "20:00", 2), "Créneau contigu");
        try {
            soap.devis(1, 0);
            throw new AssertionError("Fault attendu.");
        } catch (tn.footrent.proxy.ReservationFault attendu) {
            verifier(attendu.getFaultInfo().getStatut() == 400, "Statut SOAP Fault");
        }
        System.out.println("OK proxy généré : devis, disponibilité et SOAP Fault");
    }
}