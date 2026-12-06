# FootRent

Université de Sfax
Faculté des Sciences de Sfax
Département d’Informatique et des Communications

Filière : LSI3
Matière : Architecture SOA et services web
Année universitaire : 2026-2027

## Conception et réalisation d’une application orientée services de gestion et réservation de terrains de football

Enseignants responsables
Corinne Amel ZAYANI · Hela HAKIM · Nader BENHMED

Étudiant : ________________________________
Groupe : _________________________________

<!-- page -->
## 1. Introduction et présentation

Un responsable de centre sportif doit répondre rapidement à deux questions : quels créneaux sont libres et combien coûte une réservation ? Une liste de créneaux tenue à la main peut conduire à attribuer le même terrain à deux équipes. FootRent regroupe les informations nécessaires à la réservation et vérifie la cohérence au moment de l’enregistrement.

L’application s’adresse au responsable d’un centre sportif. Il maintient le catalogue de terrains, fixe leur tarif, suit les réservations et prépare un devis. Les formats 5v5 et 7v7 distinguent les terrains, et un statut inactif bloque les nouvelles réservations sur un terrain indisponible.

### Parcours principal

1. Consulter les terrains et sélectionner un terrain actif.
2. Saisir le nom du client, la date, l’heure et la durée.
3. Vérifier le créneau et afficher un devis en dinars tunisiens.
4. Enregistrer. Le serveur recalcule le prix et vérifie de nouveau la disponibilité.
5. Retrouver la réservation dans le tableau, puis la modifier ou la supprimer si nécessaire.

### Valeur ajoutée

Le sujet associe un devis, un planning et une contrainte de concurrence. Un même créneau peut sembler libre pour deux clients à quelques millisecondes d’intervalle. La décision finale appartient donc au serveur, qui protège la vérification et l’écriture dans une transaction SQLite.

### Organisation du rapport

Architecture et modèle · choix techniques · catalogue XML · cycle SOAP · API REST · interface JavaFX · applications réparties · tests et conclusion.

<!-- page -->
## 2. Analyse et conception

### Architecture des échanges

@architecture

Le module commun regroupe les modèles, le métier et l’accès aux données. Les modules serveurs l’utilisent chacun dans leur processus. JavaFX utilise HTTP pour les réservations et les terrains, puis JAXP sur un document local pour le catalogue XML.

### Diagramme de classes simplifié

@classes

### Modèle relationnel

terrains(id PK, nom, type, prix_horaire, actif)
reservations(id PK, terrain_id FK → terrains.id, nom_client, date_reservation, heure_debut, duree, prix_total)

Un terrain possède zéro à plusieurs réservations. Chaque réservation référence exactement un terrain. Les sommes sont stockées en millimes entiers. Les dates et heures, respectivement AAAA-MM-JJ et HH:mm, permettent une lecture directe du planning.

<!-- page -->
## 3. Choix technologiques

### Java 17, Maven et IntelliJ IDEA

Le projet est organisé en quatre modules Maven : commun, soap, rest et client. Le pom racine déclare le niveau Java 17. IntelliJ IDEA importe ce pom, tandis que Maven résout les bibliothèques, construit les JAR et assemble le WAR.

### SQLite et JDBC

SQLite persiste les deux tables dans data/footrent.db quand les scripts sont utilisés. Il suffit de partager le chemin absolu entre SOAP et REST. Base.ouvrir configure les clés étrangères et attend jusqu’à cinq secondes lorsqu’un verrou bloque SQLite. JDBC rend visibles les instructions préparées et les limites de transaction dans le code. Le script database.sql initialise trois terrains et deux réservations. PRAGMA user_version permet d’appliquer le script une seule fois.

### SOAP, REST et interface graphique

Metro implémente Jakarta XML Web Services pour la publication et le proxy. JAXB convertit le devis en XML. Jersey implémente Jakarta REST et utilise Jackson pour JSON. Le WAR est déployé sur Tomcat 10.1. JavaFX utilise des composants standards : TableView, DatePicker, ComboBox et formulaires FXML. Le thème provient d’une feuille CSS.

### Choix de l’unité monétaire

L’API expose des nombres décimaux en DT. JDBC stocke 41,125 DT sous la forme entière 41125. Les opérations sur les prix utilisent BigDecimal : un montant reste exact lors du passage JSON ou SOAP vers SQLite. Trois décimales suffisent pour exprimer un nombre entier de millimes.

<!-- page -->
## 4. Catalogue XML et XPath

Le catalogue d’échange accompagne le projet dans client/src/main/resources/xml. Il représente des terrains indépendamment des tables et du trafic réseau. Lors du chargement de l’exemple, JavaFX lit cette ressource incluse dans son JAR.

### Validation

Le XSD impose les quatre éléments nom, type, prixHoraire et actif. Les identifiants sont positifs et uniques grâce à xs:positiveInteger et xs:unique. Une restriction impose un prix strictement positif, et une énumération limite le type à 5v5 ou 7v7. Le champ actif utilise xs:boolean. CatalogueXml analyse le document avec DOM, interdit les déclarations DOCTYPE, bloque les accès externes et applique SchemaFactory puis Validator.

### Expressions et résultats

> /terrains/terrain/nom
> /terrains/terrain[normalize-space(actif)='true'
>   or normalize-space(actif)='1']/nom
> /terrains/terrain[type='5v5']/nom
> /terrains/terrain[prixHoraire < 50]/nom

La première expression renvoie Alpha Arena, Sfax Seven et Oasis Foot. La seconde renvoie Alpha Arena et Sfax Seven. Les troisième et quatrième renvoient Alpha Arena et Oasis Foot. Le fichier terrains-invalides.xml est rejeté à cause d’un prix négatif.

@image Capture_XML.png | Requête XPath exécutée dans FootRent sur le catalogue fourni.

<!-- page -->
## 5. Service SOAP et cycle de vie

IReservationWS porte les annotations @WebService, @WebMethod et @WebParam. ReservationWS implémente l’interface et délègue à FootRentService. ServeurSoap publie le service à http://localhost:8081/footrent/soap avec Endpoint.publish.

### Deux opérations

• calculerPrix(terrainId, duree) retourne le nom du terrain, le prix horaire, la durée et le total. DevisReservation utilise @XmlRootElement et @XmlAccessorType(FIELD).
• verifierDisponibilite(terrainId, date, heureDebut, duree) retourne true ou false. Le test d’un créneau occupé retourne false avec une réponse normale.

### Du contrat au client

Metro publie le WSDL à ?wsdl. Son import à ?xsd=1 décrit les éléments XML qui transportent le devis, les paramètres et le détail de la Fault. generer-proxy.ps1 récupère ces deux fichiers et remplace l’URL de l’import par un chemin relatif. Le profil Maven proxy appelle wsimport et génère des classes Jakarta sous tn.footrent.proxy. SoapClient construit le port avec le WSDL embarqué et lui donne l’adresse du serveur.

### Gestion d’erreur et résultats

ReservationFault porte @WebFault. Un terrain inexistant ou une durée invalide produit un message d’erreur et un détail de statut. VerifierClient.java a reçu le devis de 80 DT, une réponse de disponibilité pour un créneau contigu et la Fault attendue pour une durée nulle. Le script HTTP a aussi consulté le WSDL et le XSD publiés. L’import et la répétition de ces requêtes dans SoapUI restent à réaliser.

<!-- page -->
## 6. API REST et intégrité SQLite

Les ressources terrains et reservations utilisent les mêmes opérations sous /footrent/api. Api enregistre les classes Jersey et le support JSON. Les paramètres d’URI identifient l’élément à lire, modifier ou supprimer.

@rest

Les réponses 400, 404 et 409 rendent visibles les erreurs de saisie, d’existence et d’intégrité. Une erreur imprévue produit 500, avec un message simple. La contrainte de clé étrangère empêche la suppression d’un terrain possédant des réservations.

### Écriture d’une réservation

FootRentService valide le jour, le début à une heure entière et la durée de 1 à 4 heures. Dans une transaction IMMEDIATE, il vérifie ensuite l’existence et le statut du terrain, contrôle le chevauchement, calcule le prix et enregistre la réservation. Un échec déclenche rollback.

> AND ? < CAST(substr(heure_debut,1,2) AS INTEGER) + duree
> AND ? > CAST(substr(heure_debut,1,2) AS INTEGER)

Ces deux lignes de FootRentDao.libre comparent le nouvel intervalle à un intervalle existant. Le filtre id <> ? exclut la réservation modifiée. Deux intervalles contigus restent possibles. Une seconde écriture concurrente attend puis relit l’état qui vient d’être validé.

<!-- page -->
## 7. Interface graphique JavaFX

FootRentApp charge footrent.fxml et applique un thème bleu, blanc et doré. La barre latérale relie les quatre écrans et indique la page active. Dans l’en-tête, « Vérifier les services » teste le WSDL SOAP et les listes REST. Les pastilles du pied de page affichent l’état obtenu.

@image Capture_Dashboard.png | Tableau de bord en cours d’exécution, alimenté par les données du service REST.

Les quatre cartes sont calculées à partir des listes de terrains et de réservations. Le montant affiché additionne les prix enregistrés et la liste des réservations récentes est triée par identifiant décroissant. Un terrain actif peut être réservé sur un créneau libre. Sa disponibilité pour un horaire précis se vérifie dans Réservations.

Le thème Marseille Edition utilise une photographie du Stade Vélodrome de Zakarie Faibis (Randy110912), sous licence CC BY-SA 4.0. FootRent est un projet académique non affilié au club.

<!-- page -->
## 7.1. Terrains, réservations et XML Studio

@image Capture_Terrains.png | Catalogue en cours d’exécution, avec recherche locale et filtres de format et de statut.

Dans Terrains, la sélection d’une ligne remplit le formulaire. Une boîte de confirmation précède la suppression. Les actions de gestion passent par le service REST.

Dans Réservations, le formulaire et le récapitulatif affichent le terrain, le créneau et les valeurs calculées. Un changement de terrain ou de durée efface le devis. Un changement de créneau efface le résultat de disponibilité. Le contrôleur vérifie également que la saisie correspond encore à la requête quand la réponse SOAP arrive.

XML Studio réunit le contenu du fichier, la validation XSD et le résultat d’une requête XPath. La validation invalide affiche le message renvoyé par le validateur. Les appels aux services sont effectués dans une Task JavaFX, avec une indication de chargement et des messages de confirmation ou d’erreur.

<!-- page -->
## 8. Services web et applications réparties

### Client, contrat et serveur

Les échanges entre JavaFX et les serveurs passent par HTTP. Les processus peuvent fonctionner sur des machines différentes si les adresses des services sont configurées. Dans le déploiement testé, les serveurs utilisent le même poste et la même base SQLite locale.

SOAP est orienté opérations. Le WSDL décrit la signature de calculerPrix et la forme de son résultat. Le proxy côté client encode les arguments avec JAXB. Côté serveur, le dispatcher Metro joue le rôle du skeleton : lecture du message, appel de ReservationWS, puis encodage du résultat ou de la Fault.

REST est orienté ressources. Par exemple, /api/terrains/1 identifie un terrain et GET obtient sa représentation JSON. Le choix de SOAP pour les devis illustre l’utilisation d’un contrat typé. Celui de REST pour le CRUD permet d’utiliser directement les verbes et codes HTTP.

### Interopérabilité et comparaison

JavaFX est le client fourni. SoapUI peut consulter le même contrat SOAP et Postman peut envoyer les mêmes requêtes REST. Le langage du client peut varier dès lors qu’il respecte le contrat et le format.

RMI expose des appels à des objets distants Java et emploie des stubs. CORBA définit des interfaces en IDL et utilise un ORB pour relier des objets de langages différents. FootRent retrouve les rôles de proxy et de dispatcher avec Metro et présente en parallèle une API de ressources HTTP. Le WSDL et JSON font partie de ses échanges observables.

<!-- page -->
## 9. Tests, résultats et conclusion

@image Capture_Devis.png | Devis réellement reçu par JavaFX via le proxy SOAP.

### Vérifications exécutées

• Maven : construction des quatre modules avec Java 17, génération Metro du proxy et WAR déployé sous Tomcat 10.1.62.
• XML : validité, rejet d’un tarif négatif et résultats exacts des quatre XPath.
• SOAP : WSDL et XSD, devis 80 DT, créneau disponible ou occupé, Fault pour durée invalide et appels avec le proxy généré.
• REST : CRUD des deux ressources, réponses 400/404/409, recalcul du total et rejet des chevauchements. Deux POST concurrents ont renvoyé 201 et 409.
• Persistance : un terrain créé par REST a conservé son nom et son prix de 37,250 DT après redémarrage de Tomcat.
• JavaFX Marseille : quatre écrans chargés, indicateurs REST, filtres, CRUD et conflit via les boutons sur une copie SQLite. Devis, disponibilité, SOAP Fault, invalidation des résultats, XSD et XPath vérifiés. Largeurs de fenêtre contrôlées : 950, 1 100 et 1 220 pixels.

Les scénarios restent à rejouer dans SoapUI et Postman. Les captures d’écran de ces deux outils pourront être ajoutées après cette exécution.

### Conclusion

FootRent couvre le parcours du catalogue à la réservation persistante. La transaction SQLite centralise la protection contre les conflits. Une extension possible serait d’étudier les créneaux à la demi-heure tout en conservant une comparaison d’intervalles.

<!-- page -->
## 10. Code commenté : SOAP et JavaFX

### Publication du service

@code soap/src/main/java/tn/footrent/soap/ServeurSoap.java:7-13 | Endpoint.publish associe l’adresse HTTP à une instance de ReservationWS. Le crochet d’arrêt ferme le point d’accès.

### Création du proxy côté client

@code client/src/main/java/tn/footrent/client/SoapClient.java:8-17 | JavaFX instancie le port généré à partir du WSDL embarqué. Le contexte fixe l’adresse d’exécution et les délais réseau.

L’appel calculerPrix du proxy devient une requête SOAP. Le client reçoit le devis Java désérialisé selon le contrat JAXB.

<!-- page -->
## 11. Code commenté : REST et SQLite

### Création HTTP d’une réservation

@code rest/src/main/java/tn/footrent/rest/Reservations.java:21-26 | Jersey appelle creer. Le métier effectue l’écriture et la réponse 201 fournit l’URI de la réservation dans Location.

### Transaction dans la couche métier

@code commun/src/main/java/tn/footrent/metier/FootRentService.java:18-34 | La connexion est configurée en mode IMMEDIATE. Le bloc commit confirme l’opération entière et rollback annule l’écriture en cas d’erreur.

Dans enregistrerReservation, le contrôle de disponibilité, le calcul du prix et l’écriture emploient la même connexion à l’intérieur de cette transaction.

<!-- page -->
## 12. Code commenté : conflits et XPath

### Détection d’un chevauchement

@code commun/src/main/java/tn/footrent/dao/FootRentDao.java:100-109 | Les comparaisons strictes laissent les créneaux contigus libres. Le filtre id <> ? écarte la réservation en cours de modification.

### Exécution d’une requête XPath

@code client/src/main/java/tn/footrent/client/CatalogueXml.java:38-44 | Une expression prédéfinie est compilée, évaluée sur le DOM puis convertie en liste de noms pour l’interface.

Les captures de code sont générées à partir des fichiers source de FootRent. Les numéros de ligne correspondent aux fichiers lors de la génération du rapport.
