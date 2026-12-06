package tn.footrent.dao;

import org.sqlite.SQLiteConfig;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;

public final class Base {
    private final Path fichier;

    public Base() {
        String chemin = System.getProperty("footrent.db", System.getenv("FOOTRENT_DB"));
        fichier = chemin == null ? Path.of(System.getProperty("user.home"), ".footrent", "data", "footrent.db")
                                 : Path.of(chemin);
        if (!fichier.isAbsolute()) throw new IllegalArgumentException("FOOTRENT_DB doit être absolu.");
    }

    private synchronized void initialiser(Connection connexion) throws SQLException, IOException {
        // Le verrou d’écriture couvre aussi le premier démarrage simultané.
        connexion.setAutoCommit(false);
        try (Statement sql = connexion.createStatement()) {
            int version;
            try (ResultSet resultat = sql.executeQuery("PRAGMA user_version")) {
                version = resultat.getInt(1);
            }
            if (version == 0) {
                try (var script = Base.class.getResourceAsStream("/database.sql")) {
                    if (script == null) throw new IOException("database.sql introuvable.");
                    String contenu = new String(script.readAllBytes(), StandardCharsets.UTF_8);
                    for (String instruction : contenu.split(";")) {
                        if (!instruction.isBlank()) sql.executeUpdate(instruction);
                    }
                }
                sql.executeUpdate("PRAGMA user_version = 1");
            }
            connexion.commit();
        } catch (SQLException | IOException | RuntimeException e) {
            connexion.rollback();
            throw e;
        }
        connexion.setAutoCommit(true);
    }

    private boolean initialisee;

    public synchronized Connection ouvrir() throws SQLException {
        try {
            Files.createDirectories(fichier.getParent());
        } catch (IOException e) {
            throw new SQLException("Impossible de créer le dossier SQLite.", e);
        }
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        config.setBusyTimeout(5000);
        config.setTransactionMode(SQLiteConfig.TransactionMode.IMMEDIATE);
        Connection connexion = org.sqlite.JDBC.createConnection("jdbc:sqlite:" + fichier.normalize(), config.toProperties());
        try {
            if (!initialisee) {
                initialiser(connexion);
                initialisee = true;
            }
            return connexion;
        } catch (SQLException | IOException | RuntimeException e) {
            connexion.close();
            throw new SQLException("Impossible d’initialiser SQLite.", e);
        }
    }
}