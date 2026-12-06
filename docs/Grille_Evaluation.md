# Vérification de la grille officielle

Chaque critère est présenté avec les preuves obtenues et les tâches à compléter.

| Critère officiel | Fonctionnalité et fichiers | Vérification et état |
|---|---|---|
| 1. Technologies XML · 2 points | `client/src/main/resources/xml/`, `CatalogueXml` | XML valide accepté, prix négatif rejeté, quatre résultats XPath vérifiés. |
| 2. SOA, SOAP et REST · 2 points | `pom.xml`, `commun/`, `soap/`, `rest/`, `client/` | Les deux serveurs et le client ont communiqué sur HTTP. Le rapport explique la séparation des couches. |
| 3. SOAP Jakarta et JAXB · 2 points | `IReservationWS`, `ReservationWS`, `DevisReservation`, `ReservationFault`, `generer-proxy.ps1` | WSDL et XSD consultés, proxy généré et utilisé, devis et Fault reçus. Démonstration dans SoapUI à effectuer. |
| 4. REST et base · 2 points | `rest/`, `FootRentDao`, `Base`, `database.sql` | WAR exécuté dans Tomcat 10.1.62. Terrain et tarif conservés après redémarrage. |
| 5. CRUD · 2 points | `Terrains`, `Reservations`, `tests/verifier_services.py`, collection Postman | CRUD HTTP des deux entités, cas invalides et concurrence testés. Collection à rejouer dans Postman. |
| 6. Interface graphique · 2 points | `footrent.fxml`, `footrent.css`, `Controleur`, `tests/VerifierInterface.java` | Tables alimentées en REST, devis et disponibilité via le proxy, validation et XPath testés avec les boutons JavaFX. |
| 7. Vidéo explicative · 2 points | `docs/Script_Video.md` | Script prêt. Durée officielle à confirmer et vidéo à enregistrer. |
| 8. Originalité · 2 points | Présentation du rapport, `FootRentService` | Cas d’usage du centre sportif avec devis et protection des créneaux. Présentation à la soutenance. |
| 9. Applications réparties · 2 points | Rapport, `SoapClient`, `RestClient`, contrat SOAP | WSDL, proxy, dispatcher et URI expliqués. RMI et CORBA comparés dans le rapport. |
| 10. Évaluation par les pairs · 2 points | `docs/Fiche_Feedback.md` | Modèle vierge prêt. Feedback à remplir après les démonstrations des autres équipes. |

Le lien du dépôt et les livrables sont à déposer sur la plateforme universitaire après publication autorisée.