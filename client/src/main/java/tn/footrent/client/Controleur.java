package tn.footrent.client;

import com.fasterxml.jackson.databind.JsonNode;
import javafx.animation.*;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.scene.layout.BorderPane;
import javafx.util.Duration;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import javafx.stage.FileChooser;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public class Controleur {
    @FXML private BorderPane racine;
    @FXML private ScrollPane defilement;
    @FXML private Pane dashboardVue, terrainsVue, reservationsVue, xmlVue, hero;
    @FXML private Button navDashboard, navTerrains, navReservations, navXml;
    @FXML private ProgressIndicator progression;
    @FXML private Label statut, total, fichierXml, titrePage, toast, etatRest, etatSoap, etatXml;
    @FXML private Label kpiTerrains, kpiActifs, kpiReservations, kpiMontant;
    @FXML private Label resumeTerrain, resumeCreneau, resumeTarif, resumeDisponibilite;
    @FXML private TableView<JsonNode> terrains, reservations, recentes;
    @FXML private TextField nomTerrain, tarif, client, heure, recherche;
    @FXML private ComboBox<String> type, requete, filtreType, filtreActif;
    @FXML private ComboBox<ChoixTerrain> terrain;
    @FXML private ComboBox<Integer> duree;
    @FXML private DatePicker date;
    @FXML private CheckBox actif;
    @FXML private TextArea resultatXml, apercuXml;
    private final RestClient rest = new RestClient();
    private final SoapClient soap = new SoapClient();
    private final CatalogueXml catalogue = new CatalogueXml();
    private byte[] xml;
    private boolean occupe;
    private long revisionDevis, revisionCreneau;
    private final java.time.format.DateTimeFormatter dateFr =
        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private JsonNode catalogueTerrains;
    private final Map<Long, String> nomsTerrains = new HashMap<>();
    private final PauseTransition attenteToast = new PauseTransition(Duration.seconds(3));
    private FadeTransition transitionPage, transitionToast;
    private List<Button> actions;
    private final HttpClient sonde = HttpClient.newBuilder()
        .connectTimeout(java.time.Duration.ofSeconds(2)).build();

    private enum Canal { REST, SOAP, LOCAL }
    private record CleDevis(long terrain, int duree) {}
    private record Creneau(CleDevis devis, LocalDate date, String heure) {}

    private record ChoixTerrain(long id, String nom) {
        @Override public String toString() { return nom + " (#" + id + ")"; }
    }

    @FXML private void initialize() {
        colonne(terrains, "ID", "id");
        colonne(terrains, "Nom", "nom");
        colonne(terrains, "Type", "type");
        colonne(terrains, "Prix horaire", "prixHoraire");
        colonne(terrains, "Statut", "actif");
        colonne(recentes, "Client", "nomClient");
        colonne(recentes, "Terrain", "terrainId");
        colonne(recentes, "Date", "date");
        colonne(recentes, "Heure", "heureDebut");
        colonne(recentes, "Total", "prixTotal");
        colonne(reservations, "ID", "id");
        colonne(reservations, "Terrain", "terrainId");
        colonne(reservations, "Client", "nomClient");
        colonne(reservations, "Date", "date");
        colonne(reservations, "Heure", "heureDebut");
        colonne(reservations, "Durée (h)", "duree");
        colonne(reservations, "Prix total", "prixTotal");
        type.getItems().setAll("5v5", "7v7");
        type.setValue("5v5");
        filtreType.getItems().setAll("Tous les types", "5v5", "7v7");
        filtreActif.getItems().setAll("Tous les statuts", "Actifs", "Inactifs");
        filtreType.getSelectionModel().selectFirst();
        filtreActif.getSelectionModel().selectFirst();
        recherche.textProperty().addListener((o, a, b) -> filtrerTerrains());
        filtreType.valueProperty().addListener((o, a, b) -> filtrerTerrains());
        filtreActif.valueProperty().addListener((o, a, b) -> filtrerTerrains());
        duree.getItems().setAll(1, 2, 3, 4);
        duree.setValue(1);
        date.setConverter(new javafx.util.StringConverter<LocalDate>() {
            @Override public String toString(LocalDate valeur) { return valeur == null ? "" : dateFr.format(valeur); }
            @Override public LocalDate fromString(String texte) { return LocalDate.parse(texte, dateFr); }
        });
        date.setValue(LocalDate.now());
        var cadrePhoto = new javafx.scene.shape.Rectangle();
        cadrePhoto.widthProperty().bind(hero.widthProperty());
        cadrePhoto.heightProperty().bind(hero.heightProperty());
        cadrePhoto.setArcWidth(27);
        cadrePhoto.setArcHeight(27);
        hero.setClip(cadrePhoto);
        dashboardVue.lookupAll(".kpi").forEach(this::animerSurvol);
        requete.getItems().setAll("Tous les noms", "Terrains actifs", "Terrains 5v5", "Prix inférieur à 50 DT");
        requete.getSelectionModel().selectFirst();
        terrains.getSelectionModel().selectedItemProperty().addListener((o, ancien, t) -> {
            if (t == null) return;
            nomTerrain.setText(t.path("nom").asText());
            type.setValue(t.path("type").asText());
            tarif.setText(t.path("prixHoraire").asText());
            actif.setSelected(t.path("actif").asBoolean());
        });
        reservations.getSelectionModel().selectedItemProperty().addListener((o, ancien, r) -> {
            if (r == null) return;
            client.setText(r.path("nomClient").asText());
            date.setValue(LocalDate.parse(r.path("date").asText()));
            heure.setText(r.path("heureDebut").asText());
            duree.setValue(r.path("duree").asInt());
            terrain.getSelectionModel().select(terrain.getItems().stream()
                .filter(t -> t.id() == r.path("terrainId").asLong()).findFirst().orElse(null));
            total.setText(prix(r.path("prixTotal").decimalValue()));
        });
        for (var champ : List.<javafx.beans.value.ObservableValue<?>>of(terrain.valueProperty(), duree.valueProperty()))
            champ.addListener((o, a, b) -> {
                revisionDevis++;
                total.setText("—");
                resumeTarif.setText("Tarif horaire · —");
                resume();
            });
        date.valueProperty().addListener((o, a, b) -> resume());
        heure.textProperty().addListener((o, a, b) -> resume());
        actions = new ArrayList<>(List.of(navDashboard, navTerrains, navReservations, navXml));
        for (Pane vue : List.of(racine, dashboardVue, terrainsVue, reservationsVue, xmlVue))
            vue.lookupAll(".request").stream().map(Button.class::cast)
                .filter(b -> !actions.contains(b)).forEach(actions::add);
        resume();
        afficher(dashboardVue, navDashboard, "Tableau de bord");
        verifierServices();
    }

    private static String prix(BigDecimal montant) {
        return montant.stripTrailingZeros().toPlainString() + " DT";
    }

    private void colonne(TableView<JsonNode> table, String titre, String cle) {
        TableColumn<JsonNode, String> colonne = new TableColumn<>(titre);
        colonne.setCellValueFactory(cellule -> {
            JsonNode valeur = cellule.getValue().path(cle);
            String texte = switch (cle) {
                case "prixHoraire", "prixTotal" -> prix(valeur.decimalValue());
                case "actif" -> valeur.asBoolean() ? "Actif" : "Inactif";
                case "terrainId" -> nomsTerrains.getOrDefault(valeur.asLong(), "#" + valeur.asText());
                default -> valeur.asText();
            };
            return new ReadOnlyStringWrapper(texte);
        });
        if ("actif".equals(cle)) colonne.setCellFactory(c -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean vide) {
                super.updateItem(item, vide);
                setText(null);
                Label pastille = vide || item == null ? null : new Label(item);
                if (pastille != null) pastille.getStyleClass().addAll("pill", "Actif".equals(item) ? "active" : "inactive");
                setGraphic(pastille);
            }
        });
        table.getColumns().add(colonne);
    }

    private void animerSurvol(javafx.scene.Node carte) {
        var mouvement = new TranslateTransition(Duration.millis(140), carte);
        Consumer<Double> deplacer = cible -> {
            mouvement.stop();
            mouvement.setToY(cible);
            mouvement.play();
        };
        carte.setOnMouseEntered(e -> deplacer.accept(-2.0));
        carte.setOnMouseExited(e -> deplacer.accept(0.0));
    }

    private FadeTransition fondu(javafx.scene.Node noeud, int millisecondes) {
        var animation = new FadeTransition(Duration.millis(millisecondes), noeud);
        animation.setFromValue(.35);
        animation.setToValue(1);
        animation.play();
        return animation;
    }

    private void afficher(Pane page, Button navigation, String titre) {
        for (Pane vue : List.of(dashboardVue, terrainsVue, reservationsVue, xmlVue)) {
            vue.setManaged(vue == page);
            vue.setVisible(vue == page);
        }
        for (Button bouton : List.of(navDashboard, navTerrains, navReservations, navXml)) {
            bouton.getStyleClass().remove("selected");
            if (bouton == navigation) bouton.getStyleClass().add("selected");
        }
        titrePage.setText(titre);
        defilement.setVvalue(0);
        if (transitionPage != null) {
            transitionPage.stop();
            transitionPage.getNode().setOpacity(1);
        }
        transitionPage = fondu(page, 170);
    }

    @FXML private void afficherDashboard() { afficher(dashboardVue, navDashboard, "Tableau de bord"); actualiserDashboard(); }
    @FXML private void afficherTerrains() { afficher(terrainsVue, navTerrains, "Terrains"); actualiserTerrains(); }
    @FXML private void afficherReservations() { afficher(reservationsVue, navReservations, "Réservations"); actualiserReservations(); }
    @FXML private void afficherXml() { afficher(xmlVue, navXml, "XML Studio"); }
    @FXML private void nouvelleReservation() { viderReservation(); afficherReservations(); }

    @FXML private void viderReservation() {
        reservations.getSelectionModel().clearSelection();
        client.clear();
        terrain.getSelectionModel().clearSelection();
        date.setValue(LocalDate.now());
        heure.clear();
        duree.setValue(1);
        total.setText("—");
        resumeTarif.setText("Tarif horaire · —");
        resume();
        defilement.setVvalue(0);
    }

    private void etat(Label etiquette, String texte, String classe) {
        etiquette.setText(texte);
        etiquette.getStyleClass().removeAll("ok", "error");
        if (!classe.isEmpty()) etiquette.getStyleClass().add(classe);
    }

    private void notification(String texte, String classe) {
        if (texte == null || texte.isBlank()) texte = "Une erreur est survenue.";
        statut.setText(texte);
        etat(toast, texte, classe);
        toast.setVisible(true);
        toast.setManaged(true);
        if (transitionToast != null) transitionToast.stop();
        transitionToast = fondu(toast, 160);
        attenteToast.setOnFinished(e -> { toast.setVisible(false); toast.setManaged(false); });
        attenteToast.playFromStart();
    }

    private void occupation(boolean enCours) {
        occupe = enCours;
        progression.setVisible(enCours);
        progression.setManaged(enCours);
        actions.forEach(b -> b.setDisable(enCours));
        if (enCours) statut.setText("Opération en cours…");
    }

    private void connexion(Canal canal, boolean joignable) {
        if (canal == Canal.LOCAL) return;
        Label etiquette = canal == Canal.REST ? etatRest : etatSoap;
        etat(etiquette, canal.name() + (joignable ? " · Disponible" : " · Indisponible"), joignable ? "ok" : "error");
    }

    private <T> void arrierePlan(Callable<T> operation, Consumer<T> apres) {
        arrierePlan(Canal.LOCAL, operation, apres);
    }

    private <T> void arrierePlan(Canal canal, Callable<T> operation, Consumer<T> apres) {
        if (occupe) return;
        occupation(true);
        Task<T> tache = new Task<>() {
            @Override protected T call() throws Exception { return operation.call(); }
        };
        tache.setOnSucceeded(e -> {
            occupation(false);
            statut.setText("Opération terminée.");
            connexion(canal, true);
            apres.accept(tache.getValue());
        });
        tache.setOnFailed(e -> {
            occupation(false);
            Throwable erreur = tache.getException();
            if (canal == Canal.REST && erreur instanceof IOException && erreur.getCause() instanceof IOException ||
                canal == Canal.SOAP && erreur.getCause() instanceof jakarta.xml.ws.WebServiceException) {
                connexion(canal, false);
            }
            if (canal == Canal.SOAP && erreur instanceof tn.footrent.proxy.ReservationFault) connexion(canal, true);
            notification(erreur.getMessage(), "error");
        });
        Thread thread = new Thread(tache, "footrent-service");
        thread.setDaemon(true);
        thread.start();
    }

    private boolean sonder(String adresse) {
        try {
            var requete = HttpRequest.newBuilder(URI.create(adresse))
                .timeout(java.time.Duration.ofSeconds(3)).GET().build();
            var reponse = sonde.send(requete, HttpResponse.BodyHandlers.discarding());
            return reponse.statusCode() == 200;
        } catch (IOException e) {
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    @FXML private void verifierServices() {
        arrierePlan(Canal.LOCAL, () -> {
            boolean soapDisponible = sonder(System.getProperty("footrent.soap", "http://localhost:8081/footrent/soap") + "?wsdl");
            Listes listes = null;
            try { listes = chargerListes(); }
            catch (IOException ignore) { /* La pastille indique l’échec du service REST. */ }
            return new Verification(soapDisponible, listes);
        }, verification -> {
            connexion(Canal.SOAP, verification.soap());
            connexion(Canal.REST, verification.listes() != null);
            if (verification.listes() != null) actualiserDonnees(verification.listes());
            statut.setText("État des services actualisé.");
        });
    }

    private record Verification(boolean soap, Listes listes) {}
    private record Listes(JsonNode terrains, JsonNode reservations) {}

    private Listes chargerListes() throws Exception {
        return new Listes(rest.envoyer("GET", "/terrains", null), rest.envoyer("GET", "/reservations", null));
    }

    private void actualiserDonnees(Listes listes) {
        chargerTerrains(listes.terrains());
        remplir(reservations, listes.reservations());
        kpiTerrains.setText(Integer.toString(listes.terrains().size()));
        long actifs = 0;
        for (JsonNode t : listes.terrains()) if (t.path("actif").asBoolean()) actifs++;
        kpiActifs.setText(Long.toString(actifs));
        kpiReservations.setText(Integer.toString(listes.reservations().size()));
        BigDecimal montant = BigDecimal.ZERO;
        List<JsonNode> dernieres = new ArrayList<>();
        for (JsonNode r : listes.reservations()) {
            montant = montant.add(r.path("prixTotal").decimalValue());
            dernieres.add(r);
        }
        kpiMontant.setText(prix(montant));
        dernieres.sort(Comparator.comparingLong((JsonNode r) -> r.path("id").asLong()).reversed());
        recentes.getItems().setAll(dernieres.stream().limit(5).toList());
    }

    private void remplir(TableView<JsonNode> table, JsonNode liste) {
        table.getItems().clear();
        liste.forEach(table.getItems()::add);
    }

    private void chargerTerrains(JsonNode liste) {
        catalogueTerrains = liste;
        nomsTerrains.clear();
        List<ChoixTerrain> choix = new ArrayList<>();
        for (JsonNode t : liste) {
            long id = t.path("id").asLong();
            String nom = t.path("nom").asText();
            nomsTerrains.put(id, nom);
            choix.add(new ChoixTerrain(id, nom));
        }
        ChoixTerrain ancien = terrain.getValue();
        terrain.getItems().setAll(choix);
        if (ancien != null) terrain.setValue(choix.stream().filter(t -> t.id() == ancien.id()).findFirst().orElse(null));
        filtrerTerrains();
    }

    private void filtrerTerrains() {
        if (catalogueTerrains == null) return;
        String terme = recherche.getText().strip().toLowerCase(Locale.ROOT);
        String format = filtreType.getValue(), statut = filtreActif.getValue();
        JsonNode selection = terrains.getSelectionModel().getSelectedItem();
        List<JsonNode> resultat = new ArrayList<>();
        for (JsonNode t : catalogueTerrains) {
            if (t.path("nom").asText().toLowerCase(Locale.ROOT).contains(terme) &&
                ("Tous les types".equals(format) || t.path("type").asText().equals(format)) &&
                ("Tous les statuts".equals(statut) || t.path("actif").asBoolean() == "Actifs".equals(statut))) {
                resultat.add(t);
            }
        }
        terrains.getItems().setAll(resultat);
        if (selection != null) resultat.stream().filter(t -> t.path("id").equals(selection.path("id")))
            .findFirst().ifPresent(t -> terrains.getSelectionModel().select(t));
    }

    private void actualiserDashboard() { arrierePlan(Canal.REST, this::chargerListes, this::actualiserDonnees); }

    @FXML private void actualiserTerrains() {
        arrierePlan(Canal.REST, () -> rest.envoyer("GET", "/terrains", null), this::chargerTerrains);
    }

    @FXML private void actualiserReservations() { actualiserDashboard(); }

    private String chemin(TableView<JsonNode> table, String ressource) {
        JsonNode choix = table.getSelectionModel().getSelectedItem();
        if (choix == null) throw new IllegalArgumentException("Choisissez une ligne dans le tableau.");
        return ressource + "/" + choix.path("id").asLong();
    }

    private void agir(Runnable action) {
        try { action.run(); }
        catch (RuntimeException e) { notification(e.getMessage(), "error"); }
    }

    @FXML private void ajouterTerrain() { enregistrerTerrain(false); }
    @FXML private void modifierTerrain() { enregistrerTerrain(true); }

    private void enregistrerTerrain(boolean modifier) {
        agir(() -> {
            String chemin = modifier ? chemin(terrains, "/terrains") : "/terrains";
            BigDecimal prix;
            try { prix = new BigDecimal(tarif.getText().strip().replace(',', '.')); }
            catch (NumberFormatException e) { throw new IllegalArgumentException("Saisissez un tarif en DT."); }
            var lignes = Map.of("nom", nomTerrain.getText(), "type", type.getValue(), "prixHoraire", prix, "actif", actif.isSelected());
            arrierePlan(Canal.REST, () -> rest.envoyer(modifier ? "PUT" : "POST", chemin, lignes), r -> {
                notification(modifier ? "Terrain modifié." : "Terrain ajouté.", "ok");
                actualiserTerrains();
            });
        });
    }

    private long terrainId() {
        if (terrain.getValue() == null) throw new IllegalArgumentException("Choisissez un terrain.");
        return terrain.getValue().id();
    }

    private String dateIso() {
        if (date.getValue() == null) throw new IllegalArgumentException("Choisissez une date.");
        return date.getValue().toString();
    }

    private CleDevis cleDevis() {
        return new CleDevis(terrain.getValue() == null ? 0 : terrain.getValue().id(), duree.getValue());
    }

    private Creneau creneau() {
        return new Creneau(cleDevis(), date.getValue(), heure.getText().strip());
    }

    // Chaque changement de créneau invalide le dernier contrôle SOAP.
    private void resume() {
        revisionCreneau++;
        resumeTerrain.setText(terrain.getValue() == null ? "Choisir un terrain" : terrain.getValue().nom());
        String jour = date.getValue() == null ? "Date à choisir"
            : dateFr.format(date.getValue());
        String debut = heure.getText().isBlank() ? "Heure à saisir" : heure.getText().strip();
        resumeCreneau.setText(jour + " · " + debut + " · " + duree.getValue() + " h");
        etat(resumeDisponibilite, "Créneau à vérifier", "");
    }

    @FXML private void calculerPrix() {
        agir(() -> {
            terrainId();
            CleDevis choix = cleDevis();
            long version = revisionDevis;
            arrierePlan(Canal.SOAP, () -> soap.devis(choix.terrain(), choix.duree()), devis -> {
                if (version != revisionDevis) return;
                resumeTarif.setText("Tarif horaire · " + prix(devis.getPrixHoraire()));
                total.setText(prix(devis.getPrixTotal()));
                notification("Prix calculé · " + devis.getNomTerrain() + " · " + total.getText(), "ok");
            });
        });
    }

    @FXML private void disponibilite() {
        agir(() -> {
            terrainId();
            String jour = dateIso();
            Creneau choix = creneau();
            long version = revisionCreneau;
            arrierePlan(Canal.SOAP, () -> soap.disponible(choix.devis().terrain(), jour, choix.heure(),
                choix.devis().duree()), libre -> {
                if (version != revisionCreneau) return;
                String resultat = libre ? "Créneau disponible" : "Créneau occupé";
                String classe = libre ? "ok" : "error";
                etat(resumeDisponibilite, resultat, classe);
                notification(resultat, classe);
            });
        });
    }

    @FXML private void reserver() { enregistrerReservation(false); }
    @FXML private void modifierReservation() { enregistrerReservation(true); }

    private void enregistrerReservation(boolean modifier) {
        agir(() -> {
            String chemin = modifier ? chemin(reservations, "/reservations") : "/reservations";
            var saisie = Map.of("terrainId", terrainId(), "nomClient", client.getText(),
                "date", dateIso(), "heureDebut", heure.getText().strip(), "duree", duree.getValue());
            arrierePlan(Canal.REST, () -> rest.envoyer(modifier ? "PUT" : "POST", chemin, saisie), r -> {
                resume();
                notification(modifier ? "Modification enregistrée." : "Réservation enregistrée.", "ok");
                actualiserReservations();
            });
        });
    }

    private void supprimer(TableView<JsonNode> table, String ressource, Runnable rafraichir) {
        agir(() -> {
            String chemin = chemin(table, ressource);
            var alerte = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer la ligne sélectionnée ?", ButtonType.CANCEL, ButtonType.OK);
            alerte.setTitle("Confirmer la suppression");
            alerte.initOwner(racine.getScene().getWindow());
            alerte.getDialogPane().getStylesheets().addAll(racine.getStylesheets());
            alerte.setOnShown(e -> fondu(alerte.getDialogPane(), 140));
            if (alerte.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK)
                arrierePlan(Canal.REST, () -> rest.envoyer("DELETE", chemin, null), r -> {
                    notification("Suppression effectuée.", "ok");
                    rafraichir.run();
                });
        });
    }

    @FXML private void supprimerTerrain() { supprimer(terrains, "/terrains", this::actualiserTerrains); }
    @FXML private void supprimerReservation() { supprimer(reservations, "/reservations", this::actualiserReservations); }

    @FXML private void exempleXml() {
        arrierePlan(() -> {
            try (var flux = getClass().getResourceAsStream("/xml/terrains.xml")) { return flux.readAllBytes(); }
        }, bytes -> charger(bytes, "terrains.xml"));
    }

    @FXML private void ouvrirXml() {
        FileChooser choix = new FileChooser();
        choix.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichier XML", "*.xml"));
        var fichier = choix.showOpenDialog(xmlVue.getScene().getWindow());
        if (fichier != null) arrierePlan(() -> Files.readAllBytes(fichier.toPath()), bytes -> charger(bytes, fichier.getName()));
    }

    private void charger(byte[] bytes, String nom) {
        xml = bytes;
        fichierXml.setText(nom);
        apercuXml.setText(new String(bytes, StandardCharsets.UTF_8));
        etat(etatXml, "À valider", "");
        resultatXml.clear();
    }

    private byte[] xmlCharge() {
        if (xml == null) throw new IllegalArgumentException("Chargez le catalogue XML.");
        return xml;
    }

    @FXML private void validerXml() {
        agir(() -> {
            byte[] document = xmlCharge();
            arrierePlan(Canal.LOCAL, () -> {
                try { catalogue.valider(document); return null; }
                catch (org.xml.sax.SAXException e) { return e.getMessage(); }
            }, erreur -> {
                etat(etatXml, erreur == null ? "XML valide" : "XML invalide", erreur == null ? "ok" : "error");
                resultatXml.setText(erreur == null ? "XML valide selon terrains.xsd." : erreur);
                notification(etatXml.getText(), erreur == null ? "ok" : "error");
            });
        });
    }

    @FXML private void chercherXml() {
        agir(() -> {
            byte[] document = xmlCharge();
            int choix = requete.getSelectionModel().getSelectedIndex();
            arrierePlan(() -> catalogue.chercher(document, choix),
                noms -> resultatXml.setText(noms.isEmpty() ? "Aucun résultat." : String.join("\n", noms)));
        });
    }
}