# Comprendre le code de FootRent

Guide de lecture pour la soutenance LSI3. Les noms des classes et méthodes correspondent au projet FootRent Marseille Edition. Dans IntelliJ, utilise **Ctrl+N** pour ouvrir une classe par son nom.

## 1. Vue d’ensemble

FootRent aide le responsable d’un centre sportif à gérer les terrains et leurs réservations. L’application se compose de quatre modules Maven.

| Module | Rôle | Fichier à ouvrir en premier |
|---|---|---|
| commun | Modèles, règles métier, accès JDBC à SQLite | FootRentService.java |
| soap | Devis et vérification de disponibilité à distance | ServeurSoap.java |
| rest | CRUD des terrains et des réservations en JSON | Reservations.java |
| client | Interface JavaFX, appels REST et SOAP, validation XSD et XPath | Controleur.java |

```text
JavaFX
  ├── REST / HTTP / JSON ── Jersey dans Tomcat ──┐
  ├── SOAP / HTTP / XML ─── Metro et JAXB ────────┤
  │                                             └── Métier → DAO → SQLite
  └── Catalogue XML / XSD / XPath (traitement local)
```

Le fichier `pom.xml` racine déclare Java 17 et les quatre modules. Chaque module a son propre `pom.xml` avec ses dépendances. Le module REST produit un WAR pour Tomcat. Le module client se lance avec le goal Maven `javafx:run`.

## 2. Modèles, métier et SQLite — module commun

Les fichiers Java de ce module sont sous `commun/src/main/java/tn/footrent/`.

### Modèles

- **`modele/Terrain.java`** représente un terrain avec son identifiant, son nom, son format, son tarif horaire et son statut.
- **`modele/Reservation.java`** associe un terrain à un client, une date, une heure, une durée et un prix total.
- Les deux modèles sont des `record` Java. Le prix circule en dinars sous forme de `BigDecimal` et SQLite le stocke en millimes entiers. Par exemple, 40 DT correspondent à 40 000 millimes.

### Connexion et persistance

- **`dao/Base.java`** ouvre SQLite. Elle lit la propriété JVM `footrent.db` en priorité, puis la variable `FOOTRENT_DB`. Pour le lancement du projet, les deux serveurs reçoivent le même chemin absolu vers `data/footrent.db`.
- **`database.sql`** crée les tables `terrains` et `reservations` et insère les données de démonstration. `Base.initialiser` vérifie `PRAGMA user_version` et applique le script à la version zéro. Cette version est ensuite enregistrée dans SQLite.
- **`dao/FootRentDao.java`** exécute les requêtes SQL avec des `PreparedStatement`. Les marqueurs `?` reçoivent les valeurs de la requête. Les connexions et les résultats sont fermés avec *try-with-resources*.
- La clé étrangère `reservations.terrain_id` référence `terrains.id`. SQLite empêche ainsi de supprimer un terrain lié à des réservations. Le DAO traduit ce refus en erreur 409.

### Logique métier

**`metier/FootRentService.java`** est partagé par les serveurs SOAP et REST. Il valide le nom du client, le terrain actif, la date et le créneau. Le début doit être à une heure entière, la durée doit être comprise entre une et quatre heures, et la réservation peut se terminer à minuit.

`calculerPrix` applique la formule **tarif horaire × durée**. `enregistrerReservation` recalcule le total à partir du tarif en base avant l’écriture. Ainsi, un total transmis dans le JSON d’entrée ne peut pas imposer le prix enregistré.

`FootRentDao.libre` recherche un conflit sur le même terrain et le même jour. Un chevauchement existe si **le nouveau début est avant la fin existante** et si **la nouvelle fin est après le début existant**. Un créneau de 18 h à 20 h et un autre de 20 h à 22 h sont donc compatibles. Pour une modification, la condition `id <> ?` exclut la réservation en cours de modification.

**La transaction protège la vérification et l’écriture.** `Base.ouvrir` configure SQLite en mode `IMMEDIATE`. Avant la lecture du créneau, `FootRentService.executer` ouvre une transaction d’écriture. La première requête contrôle le créneau et valide l’insertion avec `commit`. Une seconde requête concurrente attend, puis contrôle l’état actualisé. Si le métier détecte un conflit, l’opération échoue et la transaction est annulée par `rollback`.

## 3. Service SOAP — module soap

Les classes sont sous `soap/src/main/java/tn/footrent/soap/`.

| Classe | Ce qu’elle fait |
|---|---|
| ServeurSoap | Sa méthode main publie ReservationWS avec Endpoint.publish sur le port 8081. |
| IReservationWS | Définit calculerPrix et verifierDisponibilite. Les annotations exposent les opérations et nomment leurs paramètres. |
| ReservationWS | Reçoit l’appel distant, appelle FootRentService et prépare la réponse. |
| DevisReservation | Objet JAXB contenant le nom du terrain, le tarif horaire, la durée et le total. |
| ReservationFault | Décrit une erreur métier SOAP avec un message et un détail de statut. |

Le **WSDL** décrit les opérations et les messages. Son **XSD généré** décrit la structure XML de ces messages. Le client embarque une copie de ces fichiers sous `client/src/main/resources/contrat/`. Metro **wsimport** a généré les classes de `client/src/main/java/tn/footrent/proxy/` à partir du WSDL. Côté serveur, Metro reçoit l’enveloppe SOAP et appelle la bonne méthode de `ReservationWS`. C’est le rôle du *dispatcher*.

**Exemple.** Pour Alpha Arena à 40 DT par heure, `calculerPrix(1, 2)` renvoie un devis de 80 DT. Un créneau occupé donne une réponse `false`. Une durée invalide donne une SOAP Fault.

## 4. API REST — module rest

Les classes sont sous `rest/src/main/java/tn/footrent/rest/`. **`Api.java`** configure Jersey sous `/api`. **`Terrains.java`** et **`Reservations.java`** exposent les ressources `/terrains` et `/reservations`. Tomcat charge le fichier `footrent.war` et appelle le code REST par l’intermédiaire de Jersey.

| Requête | Rôle | Réponse attendue en cas de succès |
|---|---|---|
| GET /reservations | Lister | 200 et une liste JSON |
| GET /reservations/{id} | Consulter une réservation | 200 et un objet JSON |
| POST /reservations | Créer | 201, objet créé et en-tête Location |
| PUT /reservations/{id} | Modifier | 200 et objet modifié |
| DELETE /reservations/{id} | Supprimer | 204 |

Les routes des terrains suivent le même modèle. Pour POST, le métier reçoit l’identifiant interne `0` pour demander une insertion. SQLite attribue l’identifiant final. Pour PUT, l’identifiant vient du chemin HTTP avec `@PathParam`. **`Erreurs.java`** renvoie un statut et un message JSON. Une saisie invalide donne 400, un élément absent 404, un conflit d’intégrité ou de créneau 409 et une erreur imprévue 500.

## 5. Interface JavaFX — module client

Les classes sont sous `client/src/main/java/tn/footrent/client/`.

- **`FootRentApp.java`** ouvre la fenêtre et charge `client/src/main/resources/footrent.fxml`. Le fichier **`footrent.fxml`** décrit les écrans et relie les boutons aux méthodes `@FXML`. Le fichier **`footrent.css`** définit le thème Marseille Edition.
- **`Controleur.java`** gère la navigation, les formulaires, les tableaux, les filtres et les messages. `arrierePlan` exécute les opérations réseau dans une `Task`, puis applique le résultat sur le thread JavaFX.
- **`RestClient.java`** envoie les requêtes HTTP avec `HttpClient`. Jackson encode les corps et lit les réponses JSON.
- **`SoapClient.java`** crée le port SOAP à partir du WSDL embarqué. Il configure l’adresse du service et les délais de connexion, puis appelle les méthodes du proxy. Le client JavaFX accède aux données opérationnelles par les services.
- **Tableau de bord.** Le contrôleur compte les terrains, les terrains actifs et les réservations, puis additionne les totaux reçus de REST. Il affiche les réservations les plus récentes selon leur identifiant. Les pastilles REST et SOAP sont mises à jour à partir de requêtes réelles.
- **Terrains.** Les filtres de nom, format et statut s’appliquent à la liste chargée depuis REST. La sélection d’une ligne remplit le formulaire.
- **Réservations.** Changer de terrain ou de durée efface le devis. Changer le créneau efface la disponibilité. Quand une réponse arrive, le contrôleur vérifie que la saisie concernée est toujours d’actualité. Le serveur REST refait la vérification au moment de l’écriture.

## 6. XML Studio — XML, XSD et XPath

Les fichiers se trouvent sous `client/src/main/resources/xml/`.

- **`terrains.xml`** contient le catalogue d’exemple.
- **`terrains-invalides.xml`** contient un prix négatif pour démontrer le rejet par le schéma.
- **`terrains.xsd`** fixe les champs, les types et les contraintes du catalogue.
- **`CatalogueXml.java`** lit le document avec JAXP et DOM, désactive les DTD et l’accès aux ressources externes puis lance la validation avec `SchemaFactory` et `Validator`. Pour les recherches, il compile une expression avec `XPathFactory` et extrait le texte des nœuds renvoyés.

Par exemple, `/terrains/terrain[prixHoraire < 50]/nom` sélectionne les noms des terrains du catalogue qui coûtent moins de 50 DT. Sur l’exemple fourni, le résultat est **Alpha Arena** et **Oasis Foot**. Le catalogue sert à l’échange et à la démonstration. Les réservations et le catalogue opérationnel sont persistés dans SQLite.

## 7. Trois parcours à expliquer devant le professeur

**Quand je clique sur « Réserver ».** `Controleur.enregistrerReservation` prépare les champs → `RestClient.envoyer` envoie un POST JSON → `Reservations.creer` appelle `FootRentService.enregistrerReservation` → le service vérifie le terrain, le créneau et le prix dans une transaction → `FootRentDao` écrit dans SQLite → Jersey répond 201 → JavaFX actualise le tableau. Si le créneau est occupé, le serveur renvoie 409.

**Quand je clique sur « Calculer le prix ».** `Controleur.calculerPrix` → `SoapClient.devis` → proxy généré → `ReservationWS.calculerPrix` → métier → devis JAXB → affichage du total. Le devis est une consultation. L’enregistrement passe ensuite par REST.

**Quand je clique sur « Valider XSD ».** Le contrôleur transmet les octets du fichier à `CatalogueXml.valider`. Le validateur charge le schéma et contrôle le document. Le résultat ou le message d’erreur s’affiche dans XML Studio.

## 8. Fichiers utiles pour la soutenance

- [Fiche de lancement](Fiche_Lancement_FootRent.md)
- [Questions et réponses sur le code](Questions_Code_FootRent.md)
- [Rapport PDF avec captures et extraits de code](Rapport_FootRent.pdf)
