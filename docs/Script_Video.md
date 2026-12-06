# Script vidéo FootRent

Le découpage ci-dessous vise environ quatre minutes. La durée officielle reste à confirmer.

1. **0:00–0:30 · Le problème.** « Un responsable de centre sportif doit connaître les créneaux libres et éviter qu’un terrain soit réservé deux fois. FootRent centralise les terrains et les réservations. »
2. **0:30–1:15 · Architecture.** Montrer le schéma du rapport. Expliquer le devis et la disponibilité dans SOAP, les ressources CRUD en REST, l’interface en JavaFX et la base SQLite partagée. Expliquer les avantages de JDBC et l’absence de service de base externe.
3. **1:15–1:50 · XML.** Dans JavaFX, valider le catalogue fourni, lancer le filtre « Prix inférieur à 50 DT », puis ouvrir et valider le fichier invalide.
4. **1:50–2:35 · SOAP.** Afficher le WSDL et son import XSD, puis jouer les requêtes SoapUI du README. Montrer le montant de 80 DT, le créneau occupé et la Fault. Pointer vers le proxy généré et le devis JAXB.
5. **2:35–3:25 · REST et JavaFX.** Jouer la collection Postman ou montrer ses étapes principales. Dans JavaFX, créer un terrain, demander un devis et réserver un créneau libre. Montrer le refus d’un chevauchement puis supprimer les données de démonstration.
6. **3:25–4:00 · Applications réparties et conclusion.** Identifier le proxy, le dispatcher Metro, le WSDL, les ressources REST et le transport HTTP. Expliquer qu’un client compatible HTTP peut dialoguer avec FootRent. Conclure sur la cohérence des réservations garantie dans SQLite.