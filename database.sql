-- Exécuté une seule fois, dans la transaction d'initialisation.
CREATE TABLE IF NOT EXISTS terrains (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nom TEXT NOT NULL CHECK(length(trim(nom)) > 0),
    type TEXT NOT NULL CHECK(type IN ('5v5', '7v7')),
    prix_horaire INTEGER NOT NULL CHECK(prix_horaire > 0),
    actif BOOLEAN NOT NULL CHECK(actif IN (0, 1))
);
CREATE TABLE IF NOT EXISTS reservations (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    terrain_id INTEGER NOT NULL REFERENCES terrains(id) ON DELETE RESTRICT,
    nom_client TEXT NOT NULL CHECK(length(trim(nom_client)) > 0),
    date_reservation TEXT NOT NULL,
    heure_debut TEXT NOT NULL,
    duree INTEGER NOT NULL CHECK(duree BETWEEN 1 AND 4),
    prix_total INTEGER NOT NULL CHECK(prix_total > 0)
);
INSERT INTO terrains (id, nom, type, prix_horaire, actif) VALUES
    (1, 'Alpha Arena', '5v5', 40000, 1),
    (2, 'Sfax Seven', '7v7', 65000, 1),
    (3, 'Oasis Foot', '5v5', 45000, 0);
INSERT INTO reservations (terrain_id, nom_client, date_reservation, heure_debut, duree, prix_total) VALUES
    (1, 'Équipe Étoile', '2027-01-15', '18:00', 2, 80000),
    (2, 'Équipe Horizon', '2027-01-15', '19:00', 1, 65000);