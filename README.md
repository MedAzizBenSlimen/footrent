# FootRent

Gestion et réservation de terrains de football pour un centre sportif. Le client JavaFX appelle SOAP pour le devis et la disponibilité, REST pour les opérations CRUD et JAXP localement pour le catalogue XML.

## Installation et lancement sous Windows

1. Installer un JDK 17, Maven et Tomcat **10.1**. Définir `JAVA_HOME` et `CATALINA_HOME` vers les dossiers installés et ajouter Maven au `PATH`. Dans IntelliJ IDEA, ouvrir le `pom.xml` racine comme projet Maven et choisir le JDK 17 pour le projet et le lanceur Maven.
2. À la racine, exécuter `mvn clean install`. Maven télécharge les dépendances et produit `rest/target/footrent.war`.
3. Dans trois terminaux distincts, depuis la racine du projet, exécuter successivement les commandes suivantes et laisser les deux serveurs tourner.

```powershell
.\lancer-soap.bat
.\lancer-rest.bat
.\lancer-client.bat
```

Le service SOAP écoute sur le port 8081 et Tomcat sur le port 8080. Pour un déploiement manuel, copier le WAR sous le nom `footrent.war` dans `%CATALINA_HOME%\webapps` puis lancer `catalina.bat run`. Une copie du WAR compilé est livrée dans `livraison/`.

Les deux scripts serveur définissent `FOOTRENT_DB` vers le chemin absolu du même fichier `data/footrent.db`. Lors d’un lancement manuel ou dans IntelliJ, définir cette variable avec la même valeur absolue dans les deux processus. La propriété JVM `-Dfootrent.db=...` est prioritaire. Sans réglage, les deux services utilisent `%USERPROFILE%\.footrent\data\footrent.db` pour le même compte Windows. `database.sql` est appliqué au premier démarrage de la base et la version SQLite est ensuite conservée.

## Contrats et scénarios

- SOAP WSDL : [contrat publié](http://localhost:8081/footrent/soap?wsdl) et [schéma généré](http://localhost:8081/footrent/soap?xsd=1). Importer le WSDL dans SoapUI et essayer `calculerPrix(1, 2)` (80 DT), `verifierDisponibilite(1, 2027-01-15, 18:00, 2)` (occupé) puis `calculerPrix(1, 5)` (SOAP Fault).
- Pour régénérer le proxy après un changement de contrat, compiler et relancer SOAP, puis exécuter `powershell -ExecutionPolicy Bypass -File .\generer-proxy.ps1`. Le script récupère le contrat publié et localise son import XSD pour permettre la construction hors service. Le profil Maven lance Metro **wsimport** et écrit les sources dans `client/src/main/java/tn/footrent/proxy/`.
- REST : `http://localhost:8080/footrent/api`. Chaque ressource `terrains` et `reservations` accepte GET et POST sur la collection, GET, PUT et DELETE sur `/{id}`. Les montants JSON sont des nombres en DT. Le serveur calcule le total lors de la création et de la modification.
- Dans Postman, importer `tests/FootRent.postman_collection.json` et exécuter la collection dans l’ordre. Les requêtes enregistrent leurs propres identifiants et retirent leurs données à la fin.
- Dans JavaFX, ouvrir Catalogue XML et charger l’exemple. Le cas négatif se trouve dans `client/src/main/resources/xml/terrains-invalides.xml`. Les quatre XPath renvoient les noms correspondant à chaque filtre.
- Pour vérifier les services avec Python 3, exécuter `python tests/verifier_services.py`. Le script couvre aussi deux requêtes concurrentes et retire ses enregistrements.
- Pour vérifier JAXP et le proxy Java depuis PowerShell, exécuter ces commandes depuis la racine après compilation et démarrage de SOAP.

```powershell
mvn -pl client dependency:build-classpath "-Dmdep.outputFile=target/classpath.txt"
$cp = Get-Content client/target/classpath.txt -Raw
& "$env:JAVA_HOME/bin/java.exe" "-Dfile.encoding=UTF-8" -cp "client/target/classes;$($cp.Trim())" tests/VerifierClient.java
```

## Structure

| Module | Responsabilité |
|---|---|
| `commun` | Modèles, JDBC, règles métier partagées |
| `soap` | Contrat annoté, devis JAXB, Fault et publication Metro |
| `rest` | Ressources Jersey, JSON et WAR Tomcat |
| `client` | JavaFX, REST, proxy SOAP et catalogue JAXP |

Les documents de soutenance se trouvent dans `docs/`.
## Interface et rapport

Le test JavaFX ouvre l’application, lit les données REST de démonstration, appelle SOAP via les boutons et vérifie le résultat XML. Il sauvegarde quatre captures sous `docs/`. Exécuter après la préparation du classpath ci-dessus, sur une session Windows graphique avec les données de démonstration.

```powershell
& "$env:JAVA_HOME/bin/java.exe" "-Dfile.encoding=UTF-8" -cp "client/target/classes;$($cp.Trim())" tests/VerifierInterface.java
```

Le rapport est modifiable dans `docs/Rapport_FootRent.md`. Renseigner les lignes Étudiant et Groupe dans ce fichier. Pour reconstruire le PDF sous Windows avec Python 3 et la police système Segoe UI, utiliser :

```powershell
python -m pip install reportlab pypdfium2 pillow
python docs/generer_rapport.py
```
### Marseille Edition

Le tableau de bord calcule ses indicateurs à partir des routes REST existantes. Le bouton **Vérifier les services** relit ces données et vérifie le WSDL. Un changement de créneau efface la disponibilité précédente. Un changement de terrain ou de durée efface le devis.

Les crédits de la photographie du Vélodrome sont dans `client/src/main/resources/marseille/credits.txt`. Le monogramme FR identifie ce projet académique non officiel.

Le test JavaFX accepte l’option `--crud` après le nom du fichier Java. Cette option crée, modifie et supprime ses propres enregistrements. Pour tester sur des instances isolées, régler `-Dfootrent.rest` et `-Dfootrent.soap` avant `-cp`, avec une copie de la base commune.