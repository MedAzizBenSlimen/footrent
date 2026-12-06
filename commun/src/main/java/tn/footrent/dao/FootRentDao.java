package tn.footrent.dao;

import tn.footrent.modele.*;
import tn.footrent.metier.Erreur;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FootRentDao {
    private static final String TERRAINS = "SELECT * FROM terrains";
    private static final String RESERVATIONS = "SELECT * FROM reservations";

    @FunctionalInterface
    private interface Lecture<T> { T lire(ResultSet ligne) throws SQLException; }

    private static PreparedStatement preparer(Connection c, String sql, Object... valeurs) throws SQLException {
        PreparedStatement p = c.prepareStatement(sql);
        try {
            for (int i = 0; i < valeurs.length; i++) p.setObject(i + 1, valeurs[i]);
            return p;
        } catch (SQLException e) {
            p.close();
            throw e;
        }
    }

    private static <T> List<T> lire(Connection c, String sql, Lecture<T> mapper, Object... valeurs) throws SQLException {
        try (var p = preparer(c, sql, valeurs); var r = p.executeQuery()) {
            List<T> lignes = new ArrayList<>();
            while (r.next()) lignes.add(mapper.lire(r));
            return lignes;
        }
    }

    private static int ecrire(Connection c, String sql, Object... valeurs) throws SQLException {
        try (var p = preparer(c, sql, valeurs)) { return p.executeUpdate(); }
    }

    private static long dernierId(Connection c) throws SQLException {
        return lire(c, "SELECT last_insert_rowid()", r -> r.getLong(1)).get(0);
    }

    private static Terrain terrain(ResultSet r) throws SQLException {
        return new Terrain(r.getLong("id"), r.getString("nom"), r.getString("type"),
            BigDecimal.valueOf(r.getLong("prix_horaire"), 3), r.getBoolean("actif"));
    }

    private static Reservation reservation(ResultSet r) throws SQLException {
        return new Reservation(r.getLong("id"), r.getLong("terrain_id"), r.getString("nom_client"),
            r.getString("date_reservation"), r.getString("heure_debut"), r.getInt("duree"),
            BigDecimal.valueOf(r.getLong("prix_total"), 3));
    }

    private static <T> T premiere(List<T> lignes, String message) {
        if (lignes.isEmpty()) throw new Erreur(404, message);
        return lignes.get(0);
    }

    public List<Terrain> terrains(Connection c) throws SQLException {
        return lire(c, TERRAINS + " ORDER BY id", FootRentDao::terrain);
    }

    public Terrain terrain(Connection c, long id) throws SQLException {
        return premiere(lire(c, TERRAINS + " WHERE id = ?", FootRentDao::terrain, id), "Terrain introuvable.");
    }

    public List<Reservation> reservations(Connection c) throws SQLException {
        return lire(c, RESERVATIONS + " ORDER BY date_reservation, heure_debut, id", FootRentDao::reservation);
    }

    public Reservation reservation(Connection c, long id) throws SQLException {
        return premiere(lire(c, RESERVATIONS + " WHERE id = ?", FootRentDao::reservation, id), "Réservation introuvable.");
    }

    public long enregistrerTerrain(Connection c, Terrain t, long millimes) throws SQLException {
        if (t.id() == 0) {
            ecrire(c, "INSERT INTO terrains(nom,type,prix_horaire,actif) VALUES(?,?,?,?)",
                t.nom(), t.type(), millimes, t.actif());
            return dernierId(c);
        }
        if (ecrire(c, "UPDATE terrains SET nom=?,type=?,prix_horaire=?,actif=? WHERE id=?",
                t.nom(), t.type(), millimes, t.actif(), t.id()) == 0) throw new Erreur(404, "Terrain introuvable.");
        return t.id();
    }

    public void supprimerTerrain(Connection c, long id) throws SQLException {
        try {
            if (ecrire(c, "DELETE FROM terrains WHERE id=?", id) == 0) throw new Erreur(404, "Terrain introuvable.");
        } catch (org.sqlite.SQLiteException e) {
            if ((e.getResultCode().code & 255) == 19) throw new Erreur(409, "Ce terrain possède des réservations.");
            throw e;
        }
    }

    public void supprimerReservation(Connection c, long id) throws SQLException {
        if (ecrire(c, "DELETE FROM reservations WHERE id=?", id) == 0) throw new Erreur(404, "Réservation introuvable.");
    }

    public boolean libre(Connection c, long terrain, String date, int debut, int fin, long exclure) throws SQLException {
        // Les heures entières permettent de comparer des intervalles en heures.
        return lire(c, """
            SELECT 1 FROM reservations
            WHERE terrain_id=? AND date_reservation=? AND id<>?
              AND ? < CAST(substr(heure_debut,1,2) AS INTEGER) + duree
              AND ? > CAST(substr(heure_debut,1,2) AS INTEGER)
            LIMIT 1
            """, r -> r.getInt(1), terrain, date, exclure, debut, fin).isEmpty();
    }

    public long enregistrerReservation(Connection c, Reservation r, long millimes) throws SQLException {
        if (r.id() == 0) {
            ecrire(c, """
                INSERT INTO reservations(terrain_id,nom_client,date_reservation,heure_debut,duree,prix_total)
                VALUES(?,?,?,?,?,?)
                """, r.terrainId(), r.nomClient(), r.date(), r.heureDebut(), r.duree(), millimes);
            return dernierId(c);
        }
        ecrire(c, """
            UPDATE reservations SET terrain_id=?,nom_client=?,date_reservation=?,heure_debut=?,duree=?,prix_total=?
            WHERE id=?
            """, r.terrainId(), r.nomClient(), r.date(), r.heureDebut(), r.duree(), millimes, r.id());
        return r.id();
    }
}