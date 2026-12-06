import tn.footrent.client.FootRentApp;
import tn.footrent.client.RestClient;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.concurrent.*;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import com.fasterxml.jackson.databind.JsonNode;

// Exerce les boutons de la vraie interface, avec les services SOAP et REST actifs.
class VerifierInterface {
    static Scene scene;
    static Stage fenetre;
    static final RestClient REST = new RestClient();
    static final String NOM = "Terrain test interface " + System.nanoTime();
    static final String CLIENT = "Équipe test interface";
    static final String JOUR = "2028-04-10";

    static <T> T fx(Callable<T> action) throws Exception {
        FutureTask<T> tache = new FutureTask<>(action);
        Platform.runLater(tache);
        return tache.get(15, TimeUnit.SECONDS);
    }

    static void attendre(Supplier<Boolean> condition, String message) throws Exception {
        for (int i = 0; i < 130; i++) {
            if (fx(condition::get)) return;
            Thread.sleep(100);
        }
        throw new AssertionError(message + " : " + fx(() -> label("#statut").getText()));
    }

    static Label label(String id) { return (Label) scene.lookup(id); }
    static TextField champ(String id) { return (TextField) scene.lookup(id); }
    @SuppressWarnings("unchecked")
    static <T> ComboBox<T> choix(String id) { return (ComboBox<T>) scene.lookup(id); }
    @SuppressWarnings("unchecked")
    static TableView<JsonNode> table(String id) { return (TableView<JsonNode>) scene.lookup(id); }

    static boolean visible(Node noeud) {
        for (Node parent = noeud; parent != null; parent = parent.getParent())
            if (!parent.isVisible()) return false;
        return true;
    }

    static Button bouton(String texte) {
        return scene.getRoot().lookupAll(".button").stream().filter(n -> n instanceof Button)
            .map(n -> (Button) n).filter(b -> b.getText().equals(texte) && visible(b)).findFirst().orElseThrow();
    }

    static void cliquer(String texte) throws Exception {
        attendre(() -> !bouton(texte).isDisabled(), "Bouton indisponible : " + texte);
        fx(() -> { bouton(texte).fire(); return null; });
    }

    static void pret() throws Exception {
        attendre(() -> !scene.lookup("#progression").isVisible(), "Attente de la requête");
    }

    static void choisirLigne(String table, String cle, String valeur) throws Exception {
        fx(() -> {
            var ligne = table(table).getItems().stream().filter(r -> r.path(cle).asText().equals(valeur))
                .findFirst().orElseThrow();
            table(table).getSelectionModel().select(ligne);
            return null;
        });
    }

    static void capture(String nom) throws Exception {
        // Laisser se terminer les transitions avant la capture.
        Thread.sleep(320);
        BufferedImage image = fx(() -> {
            var capture = scene.snapshot(null);
            int w = (int) capture.getWidth(), h = (int) capture.getHeight();
            BufferedImage resultat = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            var pixels = capture.getPixelReader();
            for (int y = 0; y < h; y++)
                for (int x = 0; x < w; x++) resultat.setRGB(x, y, pixels.getArgb(x, y));
            return resultat;
        });
        ImageIO.write(image, "png", Path.of("docs", nom + ".png").toFile());
    }

    static void verifierDimensions() throws Exception {
        for (int largeur : new int[]{950, 1100, 1220}) {
            fx(() -> { fenetre.setWidth(largeur); fenetre.setHeight(largeur == 950 ? 620 : 805); return null; });
            Thread.sleep(250);
            fx(() -> {
                var scroll = (ScrollPane) scene.lookup("#defilement");
                scene.getRoot().applyCss();
                scene.getRoot().layout();
                if (scroll.getContent().getBoundsInLocal().getWidth() > scroll.getViewportBounds().getWidth() + 2)
                    throw new AssertionError("Contenu trop large : " + largeur);
                return null;
            });
        }
    }

    static void confirmerSuppression() throws Exception {
        // Le dialogue ouvre une boucle JavaFX imbriquée : le confirmer depuis la tâche suivante.
        fx(() -> {
            Platform.runLater(() -> {
                var dialogue = javafx.stage.Window.getWindows().stream().filter(f -> f != fenetre && f.isShowing())
                    .map(f -> f.getScene().getRoot()).filter(DialogPane.class::isInstance)
                    .map(DialogPane.class::cast).findFirst().orElseThrow();
                ((Button) dialogue.lookupButton(ButtonType.OK)).fire();
            });
            bouton("Supprimer").fire();
            return null;
        });
        pret();
    }

    static void verifierCrud() throws Exception {
        cliquer("Terrains");
        pret();
        fx(() -> { champ("#nomTerrain").setText(NOM); champ("#tarif").setText("42,500"); return null; });
        cliquer("Ajouter un terrain");
        pret();
        choisirLigne("#terrains", "nom", NOM);
        fx(() -> { champ("#tarif").setText("44"); return null; });
        cliquer("Modifier");
        pret();
        attendre(() -> table("#terrains").getItems().stream()
            .anyMatch(t -> t.path("nom").asText().equals(NOM) && t.path("prixHoraire").asDouble() == 44), "PUT terrain");
        cliquer("Réservations");
        pret();
        fx(() -> {
            champ("#client").setText(CLIENT);
            var choix = choix("#terrain");
            choix.setValue(choix.getItems().stream().filter(t -> t.toString().startsWith(NOM)).findFirst().orElseThrow());
            ((DatePicker) scene.lookup("#date")).setValue(LocalDate.parse(JOUR));
            champ("#heure").setText("18:00");
            choix("#duree").setValue(2);
            return null;
        });
        cliquer("Vérifier la disponibilité");
        attendre(() -> label("#resumeDisponibilite").getText().equals("Créneau disponible"), "Créneau libre");
        cliquer("Réserver");
        pret();
        choisirLigne("#reservations", "nomClient", CLIENT);
        cliquer("Réserver");
        attendre(() -> label("#toast").getText().contains("chevauche"), "Conflit REST visible");
        fx(() -> { champ("#heure").setText("20:00"); return null; });
        cliquer("Modifier");
        pret();
        attendre(() -> table("#reservations").getItems().stream()
            .anyMatch(r -> r.path("nomClient").asText().equals(CLIENT) && r.path("heureDebut").asText().equals("20:00")), "PUT réservation");
        choisirLigne("#reservations", "nomClient", CLIENT);
        confirmerSuppression();
        attendre(() -> table("#reservations").getItems().stream()
            .noneMatch(r -> r.path("nomClient").asText().equals(CLIENT)), "DELETE réservation");
        cliquer("Terrains");
        pret();
        choisirLigne("#terrains", "nom", NOM);
        confirmerSuppression();
        attendre(() -> table("#terrains").getItems().stream().noneMatch(t -> t.path("nom").asText().equals(NOM)), "DELETE terrain");
    }

    static void nettoyer() throws Exception {
        for (var t : REST.envoyer("GET", "/terrains", null)) {
            if (!t.path("nom").asText().equals(NOM)) continue;
            long id = t.path("id").asLong();
            for (var r : REST.envoyer("GET", "/reservations", null))
                if (r.path("terrainId").asLong() == id)
                    REST.envoyer("DELETE", "/reservations/" + r.path("id").asLong(), null);
            REST.envoyer("DELETE", "/terrains/" + id, null);
        }
    }

    public static void main(String[] args) throws Exception {
        Platform.startup(() -> {});
        try {
            fx(() -> {
                fenetre = new Stage();
                new FootRentApp().start(fenetre);
                scene = fenetre.getScene();
                return null;
            });
            attendre(() -> label("#etatRest").getText().equals("REST · Disponible") &&
                label("#etatSoap").getText().equals("SOAP · Disponible"), "Disponibilité des services");
            if (!fx(() -> Integer.parseInt(label("#kpiTerrains").getText()) >= 3 &&
                Integer.parseInt(label("#kpiReservations").getText()) >= 2)) throw new AssertionError("KPI REST");
            capture("Capture_Dashboard");
            cliquer("Terrains");
            pret();
            fx(() -> { champ("#recherche").setText("Alpha"); choix("#filtreType").setValue("5v5"); return null; });
            attendre(() -> table("#terrains").getItems().size() == 1, "Filtres terrains");
            fx(() -> { choix("#filtreActif").setValue("Inactifs"); return null; });
            attendre(() -> table("#terrains").getItems().isEmpty(), "Filtre statut");
            fx(() -> { champ("#recherche").clear(); choix("#filtreType").setValue("Tous les types");
                choix("#filtreActif").setValue("Tous les statuts"); return null; });
            capture("Capture_Terrains");
            cliquer("Réservations");
            pret();
            choisirLigne("#reservations", "id", "1");
            cliquer("Calculer le prix");
            attendre(() -> label("#total").getText().equals("80 DT") &&
                label("#resumeTarif").getText().contains("40 DT"), "Devis SOAP");
            cliquer("Vérifier la disponibilité");
            attendre(() -> label("#resumeDisponibilite").getText().contains("Créneau occupé"), "Disponibilité SOAP");
            verifierDimensions();
            capture("Capture_Devis");
            fx(() -> { champ("#heure").setText("20:00"); return null; });
            attendre(() -> label("#resumeDisponibilite").getText().equals("Créneau à vérifier") &&
                label("#total").getText().equals("80 DT"), "Invalider la disponibilité lors d’un changement d’heure");
            fx(() -> { choix("#duree").setValue(1); return null; });
            attendre(() -> label("#total").getText().equals("—"), "Invalider le devis lors d’un changement de durée");
            fx(() -> { champ("#heure").setText("20:30"); return null; });
            cliquer("Vérifier la disponibilité");
            attendre(() -> label("#statut").getText().contains("Heure entière"), "SOAP Fault visible");
            cliquer("XML Studio");
            cliquer("Charger terrains.xml");
            attendre(() -> label("#fichierXml").getText().equals("terrains.xml"), "Chargement XML");
            cliquer("Valider XSD");
            attendre(() -> label("#etatXml").getText().equals("XML valide"), "Validation XSD");
            cliquer("Exécuter XPath");
            attendre(() -> ((TextArea) scene.lookup("#resultatXml")).getText().contains("Alpha Arena"), "XPath");
            capture("Capture_XML");
            if (args.length > 0 && args[0].equals("--crud")) {
                try { verifierCrud(); } finally { nettoyer(); }
            }
            System.out.println("OK JavaFX Marseille : KPI, filtres, SOAP, invalidation, XSD, XPath et tailles 950/1100/1220");
            if (args.length > 0 && args[0].equals("--crud")) System.out.println("OK CRUD JavaFX sur deux ressources et conflit REST");
        } finally {
            Platform.exit();
        }
    }
}