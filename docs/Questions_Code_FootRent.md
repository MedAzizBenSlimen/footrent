# Questions sur le code de FootRent

Réponses courtes à dire à l’oral. Dans IntelliJ, utilise **Ctrl+N** pour ouvrir la classe citée, puis cherche la méthode indiquée.

## 1. Que se passe-t-il quand je clique sur « Réserver » ?

`Controleur.enregistrerReservation` lit les champs et déclenche une `Task`. `RestClient.envoyer` adresse un POST JSON à `/reservations`. Jersey appelle `Reservations.creer`, le métier vérifie et enregistre dans SQLite, puis le contrôleur recharge le tableau.

## 2. Que se passe-t-il quand je clique sur « Calculer prix » ?

`Controleur.calculerPrix` transmet l’identifiant et la durée à `SoapClient.devis`. Le proxy appelle `ReservationWS.calculerPrix`. Le métier multiplie le tarif par la durée. JAXB transporte le devis et JavaFX affiche le total.

## 3. À quoi servent les deux classes IReservationWS ?

Celle du package `tn.footrent.soap` définit le contrat côté serveur. Celle de `tn.footrent.proxy` est produite par wsimport à partir du WSDL et sert au client.

## 4. Quelle ligne ouvre le service SOAP ?

Dans `ServeurSoap.main`, `Endpoint.publish(adresse, new ReservationWS())` publie le service HTTP sur le port 8081.

## 5. Où le proxy lit-il le contrat et choisit-il l’adresse du serveur ?

Dans `SoapClient.port`, `getResource` charge `/contrat/reservation.wsdl`. `BindingProvider.ENDPOINT_ADDRESS_PROPERTY` fixe l’adresse utilisée pour les requêtes.

## 6. Pourquoi le serveur SOAP peut-il être arrêté pendant la compilation ?

Les classes générées, le WSDL et le XSD sont déjà présents dans le module client. Il faut démarrer SOAP si on veut récupérer le contrat publié et régénérer le proxy.

## 7. Que contient ReservationFault ?

`ReservationFault` porte `@WebFault`. Elle fournit un message et un détail avec un code métier. Côté client, le proxy lève l’exception générée lorsque le serveur envoie cette Fault.

## 8. Quand le serveur SOAP répond-il false ?

`verifierDisponibilite` retourne `false` pour un créneau occupé. Une durée invalide ou un terrain introuvable déclenche une Fault.

## 9. Comment Jersey trouve-t-il la méthode à appeler ?

`Api` définit `/api`, `Reservations` porte `@Path("/reservations")`, et `@POST` sélectionne `creer` pour la collection. Pour `PUT /reservations/{id}`, `@PathParam` fournit la valeur de l’identifiant.

## 10. Pourquoi Response.created est-elle utilisée ?

Elle construit une réponse HTTP 201 et renseigne `Location` avec l’URI qui permet de relire la réservation. Le corps contient la réservation enregistrée.

## 11. Quelle différence entre les identifiants de POST et PUT ?

`Reservations.creer` transmet `0` au métier pour demander une insertion et laisser SQLite attribuer l’identifiant. `Reservations.modifier` transmet l’identifiant de l’URI pour une mise à jour.

## 12. Qui décide du prix enregistré si le JSON contient déjà un total ?

`FootRentService.enregistrerReservation` relit le tarif du terrain et recalcule le total en multipliant par la durée. Le prix fourni par le client est ignoré.

## 13. Pourquoi Java utilise-t-il BigDecimal et SQLite des entiers ?

`BigDecimal` représente les DT exactement. `millimes` décale la virgule de trois positions et utilise `longValueExact`. Par exemple, 41,125 DT devient 41125 millimes.

## 14. Comment lire la condition de chevauchement ?

Dans `FootRentDao.libre`, les créneaux se chevauchent si le nouveau début est avant la fin existante et la nouvelle fin après le début existant. Ainsi, 18:00–20:00 et 20:00–22:00 sont contigus et acceptés.

## 15. Pourquoi le SQL exclut-il id <> ? lors d’une modification ?

La réservation modifiée est encore en base au moment du contrôle. Ignorer sa propre ligne évite de la considérer comme un conflit. Les autres réservations restent contrôlées.

## 16. Que se passe-t-il si deux requêtes veulent réserver le même créneau ?

`Base.ouvrir` configure SQLite en mode IMMEDIATE. La transaction prend le verrou d’écriture avant la vérification. La deuxième requête attend puis voit la réservation validée par la première et reçoit un 409.

## 17. Que font commit, rollback et try-with-resources ?

`commit` valide les écritures de la transaction. `rollback` les annule en cas d’échec. `try-with-resources` ferme la connexion JDBC à la sortie du bloc.

## 18. Comment SOAP et REST trouvent-ils la même base ?

`Base` lit `FOOTRENT_DB` ou la propriété JVM `footrent.db` si elle est définie. Avec la configuration de lancement, les deux processus pointent sur le même chemin absolu `data/footrent.db`.

## 19. Pourquoi les données d’exemple ne sont-elles pas réinsérées à chaque démarrage ?

`Base.initialiser` lit `PRAGMA user_version`. À la version zéro, elle exécute `database.sql` et enregistre la version 1 dans la même transaction.

## 20. Pourquoi supprimer un terrain lié renvoie-t-il 409 ?

La clé étrangère `reservations.terrain_id` est activée sur chaque connexion. SQLite refuse la suppression d’un terrain référencé. `FootRentDao.supprimerTerrain` traduit ce refus en conflit.

## 21. Pourquoi les boutons restent-ils utilisables pendant un appel réseau ?

`Controleur.arrierePlan` exécute l’appel dans une `Task` en arrière-plan. `setOnSucceeded` et `setOnFailed` traitent ensuite le résultat sur le thread JavaFX.

## 22. Quelle différence entre CatalogueXml.valider et CatalogueXml.chercher ?

`valider` charge `terrains.xsd` et fait vérifier le document par un `Validator`. `chercher` compile un XPath et extrait les noms des nœuds correspondants.

## 23. Pourquoi les déclarations DOCTYPE sont-elles désactivées ?

`CatalogueXml.lire` analyse des fichiers XML choisis par l’utilisateur. Le catalogue n’a besoin ni de DOCTYPE ni de ressources externes, donc le parseur désactive ces accès.

## 24. Pourquoi modifier terrains.xml ne change-t-il pas les réservations ?

`CatalogueXml` lit un catalogue d’échange dans JavaFX. Les écritures opérationnelles passent par les routes REST et le DAO SQLite. Ces deux parcours ont des sources distinctes.

## Trois parcours à montrer dans IntelliJ

| Si le professeur demande… | Ouvre ces classes dans l’ordre |
|---|---|
| « Montrez-moi un appel SOAP de bout en bout » | Controleur → SoapClient → ReservationWS → FootRentService |
| « Prouvez-moi qu’une double réservation est bloquée » | Reservations → FootRentService → Base → FootRentDao |
| « Montrez-moi comment vous validez et interrogez un XML » | CatalogueXml → terrains.xsd → requêtes REQUETES dans CatalogueXml |
