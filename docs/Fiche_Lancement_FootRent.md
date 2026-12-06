# FootRent — fiche de lancement manuel sous Windows

Projet : C:\Users\Aziz\Desktop\footrent
Dans IntelliJ IDEA, ouvrir le pom.xml racine comme projet Maven et sélectionner le JDK 17.

## 1. Compiler dans un terminal PowerShell IntelliJ

```powershell
Set-Location 'C:\Users\Aziz\Desktop\footrent'
$env:JAVA_HOME = 'C:\Users\Aziz\.jdks\openjdk-17.0.2'
$mvn = 'C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.3\plugins\maven-plugin\lib\maven3\bin\mvn.cmd'
& $mvn -version
& $mvn clean install
```

Attendre BUILD SUCCESS. Le fichier REST est construit dans rest\target\footrent.war. Pour une relance du même build, passer directement à l’étape 2.

## 2. Lancer SOAP dans IntelliJ

Dans **Run → Edit Configurations → + → Application**, configurer :

| Champ | Valeur |
|---|---|
| Name | FootRent SOAP |
| Main class | tn.footrent.soap.ServeurSoap |
| Use classpath of module | soap |
| JRE | Project SDK (17) |
| Environment variables | FOOTRENT_DB=C:\Users\Aziz\Desktop\footrent\data\footrent.db |

Sélectionner **FootRent SOAP** et cliquer sur le triangle vert. Attendre la ligne WSDL, puis laisser SOAP actif.

- WSDL : http://localhost:8081/footrent/soap?wsdl
- XSD SOAP : http://localhost:8081/footrent/soap?xsd=1

## 3. Déployer et lancer REST dans un terminal PowerShell séparé

```powershell
Set-Location 'C:\Users\Aziz\Desktop\footrent'
$env:JAVA_HOME = 'C:\Users\Aziz\.jdks\openjdk-17.0.2'
$env:CATALINA_HOME = "$env:LOCALAPPDATA\Temp\footrent-tools\apache-tomcat-10.1.62"
$env:FOOTRENT_DB = 'C:\Users\Aziz\Desktop\footrent\data\footrent.db'
Copy-Item '.\rest\target\footrent.war' "$env:CATALINA_HOME\webapps\footrent.war" -Force
& "$env:CATALINA_HOME\bin\catalina.bat" run
```

Attendre Server startup et laisser ce terminal ouvert. Vérifier le JSON sur http://localhost:8080/footrent/api/terrains.

## 4. Lancer JavaFX

Revenir au terminal de compilation, où JAVA_HOME et $mvn sont déjà définis :

```powershell
& $mvn -pl client javafx:run
```

Dans une nouvelle fenêtre Windows PowerShell, reprendre les trois premières lignes de l’étape 1 avant cette commande. La fenêtre FootRent s’ouvre sur Terrains.

## Démonstration rapide

- Terrains : Alpha Arena, Sfax Seven et Oasis Foot avec les données de démonstration.
- Réservations : sélectionner la réservation d’Équipe Étoile pour Alpha Arena, le 15 janvier 2027 à 18:00 pour 2 heures. Cliquer sur **Calculer prix** (80 DT), puis **Vérifier disponibilité** (créneau occupé).
- Catalogue XML : cliquer sur **Charger terrains.xml**, puis **Valider XSD**. Sélectionner **Prix inférieur à 50 DT** et cliquer sur **Exécuter XPath**. Résultat : Alpha Arena et Oasis Foot.

## Arrêter ou libérer les ports

Fermer JavaFX. Arrêter Tomcat avec Ctrl+C dans son terminal. Arrêter SOAP avec le carré rouge dans l’onglet Run d’IntelliJ.

```powershell
Get-NetTCPConnection -LocalPort 8080,8081 -State Listen -ErrorAction SilentlyContinue |
    Select-Object LocalPort, OwningProcess
```

Si un port est encore occupé, remplacer 12345 par le PID affiché. Vérifier la ligne de commande avant d’arrêter le processus. Utiliser Stop-Process uniquement si le PID correspond à ton ancien serveur FootRent ou Tomcat.

```powershell
Get-CimInstance Win32_Process -Filter 'ProcessId = 12345' |
    Format-List Name, CommandLine
Stop-Process -Id 12345
```

## Compte rendu

- PDF : [Rapport_FootRent.pdf](Rapport_FootRent.pdf)
- Source modifiable : [Rapport_FootRent.md](Rapport_FootRent.md)
