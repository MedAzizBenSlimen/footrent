package tn.footrent.metier;

import tn.footrent.dao.*;
import tn.footrent.modele.*;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class FootRentService {
    private final Base base = new Base();
    private final FootRentDao dao = new FootRentDao();

    @FunctionalInterface
    private interface Operation<T> { T executer(Connection c) throws SQLException; }

    private <T> T executer(boolean transaction, Operation<T> operation) {
        try (Connection c = base.ouvrir()) {
            if (!transaction) return operation.executer(c);
            // Avec la configuration IMMEDIATE, SQLite réserve l’écriture avant la lecture.
            c.setAutoCommit(false);
            try {
                T resultat = operation.executer(c);
                c.commit();
                return resultat;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur d’accès à SQLite.", e);
        }
    }

    public List<Terrain> terrains() { return executer(false, dao::terrains); }
    public Terrain terrain(long id) { return executer(false, c -> dao.terrain(c, id)); }
    public List<Reservation> reservations() { return executer(false, dao::reservations); }
    public Reservation reservation(long id) { return executer(false, c -> dao.reservation(c, id)); }

    public Terrain enregistrerTerrain(long id, Terrain saisie) {
        if (saisie == null) throw new Erreur(400, "Terrain obligatoire.");
        String nom = nom(saisie.nom(), "terrain");
        if (!"5v5".equals(saisie.type()) && !"7v7".equals(saisie.type())) throw new Erreur(400, "Type 5v5 ou 7v7 attendu.");
        long prix = millimes(saisie.prixHoraire());
        return executer(true, c -> dao.terrain(c, dao.enregistrerTerrain(c,
            new Terrain(id, nom, saisie.type(), saisie.prixHoraire(), saisie.actif()), prix)));
    }

    public void supprimerTerrain(long id) { executer(false, c -> { dao.supprimerTerrain(c, id); return null; }); }
    public void supprimerReservation(long id) { executer(false, c -> { dao.supprimerReservation(c, id); return null; }); }

    private static String nom(String valeur, String champ) {
        if (valeur == null || valeur.isBlank()) throw new Erreur(400, "Nom obligatoire (" + champ + ").");
        return valeur.strip();
    }

    private static long millimes(BigDecimal prix) {
        try {
            if (prix == null || prix.signum() <= 0) throw new ArithmeticException();
            return prix.movePointRight(3).longValueExact();
        } catch (ArithmeticException e) {
            throw new Erreur(400, "Prix positif et représentable en millimes attendu.");
        }
    }

    private static void verifierDuree(int duree) {
        if (duree < 1 || duree > 4) throw new Erreur(400, "Durée comprise entre 1 et 4 heures attendue.");
    }

    private static int debut(String date, String heure, int duree) {
        verifierDuree(duree);
        try {
            if (date == null || !date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) throw new Erreur(400, "Date au format AAAA-MM-JJ attendue.");
            LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            throw new Erreur(400, "Date invalide.");
        }
        if (heure == null || !heure.matches("([01][0-9]|2[0-3]):00")) throw new Erreur(400, "Heure entière au format HH:00 attendue.");
        int debut = Integer.parseInt(heure.substring(0, 2));
        if (debut + duree > 24) throw new Erreur(400, "Le créneau dépasse minuit.");
        return debut;
    }

    private Terrain terrainActif(Connection c, long id) throws SQLException {
        Terrain terrain = dao.terrain(c, id);
        if (!terrain.actif()) throw new Erreur(400, "Le terrain est inactif.");
        return terrain;
    }

    public record Devis(Terrain terrain, BigDecimal total) {}

    public Devis calculerPrix(long id, int duree) {
        verifierDuree(duree);
        return executer(false, c -> devis(terrainActif(c, id), duree));
    }

    private static Devis devis(Terrain terrain, int duree) {
        return new Devis(terrain, terrain.prixHoraire().multiply(BigDecimal.valueOf(duree)));
    }

    public boolean disponible(long terrain, String date, String heure, int duree) {
        int debut = debut(date, heure, duree);
        return executer(false, c -> {
            terrainActif(c, terrain);
            return dao.libre(c, terrain, date, debut, debut + duree, 0);
        });
    }

    public Reservation enregistrerReservation(long id, Reservation saisie) {
        if (saisie == null) throw new Erreur(400, "Réservation obligatoire.");
        String client = nom(saisie.nomClient(), "client");
        int debut = debut(saisie.date(), saisie.heureDebut(), saisie.duree());
        return executer(true, c -> {
            if (id != 0) dao.reservation(c, id);
            Terrain terrain = terrainActif(c, saisie.terrainId());
            if (!dao.libre(c, terrain.id(), saisie.date(), debut, debut + saisie.duree(), id))
                throw new Erreur(409, "Ce créneau chevauche une réservation.");
            BigDecimal total = devis(terrain, saisie.duree()).total();
            Reservation reservation = new Reservation(id, terrain.id(), client, saisie.date(),
                saisie.heureDebut(), saisie.duree(), total);
            return dao.reservation(c, dao.enregistrerReservation(c, reservation, millimes(total)));
        });
    }
}