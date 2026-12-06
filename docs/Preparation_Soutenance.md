# Préparation à la soutenance

### 1. Pourquoi FootRent ?

Le responsable voit les tarifs, les créneaux et les réservations d’un centre sportif. Le même projet illustre des consultations à distance et des écritures cohérentes.

### 2. Pourquoi SOA ?

Les fonctions sont accessibles via des contrats réseau indépendants de l’interface graphique.

### 3. Pourquoi SOAP et REST ?

SOAP expose deux opérations de calcul et de disponibilité. REST expose des collections et des ressources que l’on crée, lit, modifie et supprime.

### 4. SOAP et REST, quelle différence dans FootRent ?

SOAP échange des enveloppes XML selon un WSDL. REST utilise des URI, des verbes et des statuts HTTP avec du JSON.

### 5. À quoi sert le WSDL ?

Il décrit le point d’accès, les opérations, les messages et leur liaison au protocole SOAP.

### 6. À quoi sert JAXB ?

Il lie les champs Java de DevisReservation aux éléments XML du message SOAP.

### 7. Pourquoi @XmlAccessorType(FIELD) ?

JAXB lit les champs du devis. Le constructeur sans argument permet l’instanciation.

### 8. Que fait @WebService ?

L’annotation expose l’interface IReservationWS et rattache l’implémentation ReservationWS à ce contrat.

### 9. Que font @WebMethod et @WebParam ?

Ils identifient l’opération et nomment les paramètres visibles dans le contrat.

### 10. Qui publie le service ?

ServeurSoap appelle Endpoint.publish et garde le processus vivant sur le port 8081.

### 11. Comment le proxy a-t-il été généré ?

generer-proxy.ps1 récupère WSDL et XSD, puis lance Metro wsimport avec le profil Maven proxy.

### 12. Comment fonctionne le proxy ?

Il transforme un appel Java en enveloppe SOAP, envoie la requête HTTP et désérialise la réponse selon le contrat.

### 13. Où est le skeleton ?

Le dispatcher Metro reçoit l’enveloppe, convertit les paramètres et invoque la méthode ReservationWS.

### 14. Qu’est-ce qu’une SOAP Fault ?

Une réponse SOAP d’erreur. ReservationFault transmet un message et un détail avec le code métier.

### 15. Pourquoi SQLite ?

Une base relationnelle locale stocke les deux tables dans un fichier sans serveur externe.

### 16. Pourquoi JDBC ?

Il donne accès à SQL, aux transactions et aux clés étrangères avec peu de couches à expliquer.

### 17. À quoi sert PreparedStatement ?

Il lie les valeurs aux paramètres SQL et conserve la structure de la requête.

### 18. Comment éviter une fuite de connexion ?

Les connexions, statements et résultats sont fermés avec try-with-resources.

### 19. Comment les serveurs retrouvent-ils le même fichier ?

Ils lisent le même chemin absolu FOOTRENT_DB, avec une éventuelle priorité pour footrent.db côté JVM.

### 20. Comment initialiser la base ?

Base lit PRAGMA user_version dans une transaction, applique le script à la version zéro et fixe la version à un.

### 21. Que font @ApplicationPath et @Path ?

Api fixe /api. Les classes Terrains et Reservations fixent le nom de la ressource.

### 22. Pourquoi GET et POST ?

GET consulte une collection ou un élément. POST crée dans la collection et renvoie 201 avec Location.

### 23. Pourquoi PUT et DELETE ?

PUT modifie à l’URI de l’élément. DELETE retire la ressource et renvoie 204 si l’opération réussit.

### 24. Quand reçoit-on 400, 404 ou 409 ?

400 indique une entrée invalide, 404 un élément absent et 409 un créneau en conflit ou un terrain référencé.

### 25. Comment le prix est-il calculé ?

FootRentService multiplie le prix horaire par la durée, par exemple 40 DT × 2 = 80 DT.

### 26. Pourquoi stocker des millimes ?

Un entier représente une somme exacte. BigDecimal assure la conversion vers des dinars dans les services.

### 27. Comment le chevauchement est-il détecté ?

Le nouveau début doit être avant la fin existante et la nouvelle fin après le début existant pour qu’il y ait conflit.

### 28. Pourquoi un créneau à 20:00 est-il libre après 18:00–20:00 ?

La comparaison est stricte. Deux intervalles peuvent se toucher.

### 29. Comment empêcher deux écritures concurrentes ?

IMMEDIATE réserve l’écriture avant la lecture de disponibilité. La requête suivante attend puis contrôle les données validées.

### 30. Comment la modification évite-t-elle un conflit avec elle-même ?

Le DAO exclut l’identifiant de la réservation modifiée avec id <> ?.

### 31. Pourquoi le total envoyé par le client est-il ignoré ?

Le service relit le tarif et calcule le total dans la transaction de réservation.

### 32. Pourquoi activer les clés étrangères à chaque connexion ?

SQLite applique ce réglage par connexion. La suppression d’un terrain avec réservations doit échouer.

### 33. À quoi servent XML et XSD ?

Le catalogue XML décrit les terrains. Le XSD impose structure, identifiants uniques, prix positifs et types autorisés.

### 34. Comment fonctionne XPath ?

CatalogueXml compile une expression, l’évalue sur le document DOM et extrait les noms des nœuds trouvés.

### 35. Quel est le rôle des deux XSD ?

terrains.xsd décrit le catalogue. reservation.xsd décrit les messages qui transitent par SOAP.

### 36. Comment JavaFX consomme-t-il les services ?

Le contrôleur appelle RestClient pour JSON et SoapClient pour le proxy Metro. Une Task exécute les appels en arrière-plan.

### 37. Quel lien avec les applications réparties ?

Les composants communiquent par HTTP et peuvent tourner sur des machines distinctes. Les deux serveurs utilisent ici le même stockage du centre.

### 38. Comment situer RMI et CORBA ?

RMI expose des objets distants principalement Java. CORBA propose une IDL et un ORB pour plusieurs langages. FootRent expose des contrats ou ressources accessibles par HTTP.

## Classes à ouvrir pendant la soutenance

| Classe | Méthodes à montrer |
|---|---|
| `Base` | `ouvrir` configure la connexion et `initialiser` charge les données une fois |
| `FootRentDao` | `libre` filtre les créneaux, `enregistrerReservation` effectue INSERT ou UPDATE |
| `FootRentService` | `executer` encadre la transaction, `debut` valide le créneau, `devis` multiplie tarif et durée |
| `ReservationWS` | `calculerPrix` construit le devis JAXB, `verifierDisponibilite` interroge le métier |
| `Terrains`, `Reservations` | `lister`, `lire`, `creer`, `modifier`, `supprimer` exposent le CRUD |
| `Controleur` | `arrierePlan` lance une tâche JavaFX, `enregistrerReservation` collecte les champs |
| `RestClient`, `SoapClient` | `envoyer` transmet JSON, `port` configure le proxy |
| `CatalogueXml` | `valider` applique le XSD et `chercher` évalue XPath |