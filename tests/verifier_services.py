"""Tests reproductibles avec Python 3 standard, les deux serveurs démarrés."""
from concurrent.futures import ThreadPoolExecutor
import json
from urllib.request import Request, urlopen
from urllib.error import HTTPError
import xml.etree.ElementTree as ET

REST = "http://localhost:8080/footrent/api"
SOAP = "http://localhost:8081/footrent/soap"


def appel(url, methode="GET", data=None, type_contenu="application/json"):
    req = Request(url, data=data, method=methode, headers={"Content-Type": type_contenu})
    try:
        with urlopen(req, timeout=12) as reponse:
            return reponse.status, reponse.read()
    except HTTPError as erreur:
        return erreur.code, erreur.read()


def rest(methode, chemin, statut, corps=None):
    data = json.dumps(corps).encode() if corps is not None else None
    code, reponse = appel(REST + chemin, methode, data)
    assert code == statut, (methode, chemin, code, reponse)
    return json.loads(reponse) if reponse else None


def soap(operation, parametres, statut=200):
    arguments = "".join(f"<{k}>{v}</{k}>" for k, v in parametres.items())
    enveloppe = f"""<s:Envelope xmlns:s="http://schemas.xmlsoap.org/soap/envelope/"
      xmlns:f="https://footrent.tn/soap"><s:Body><f:{operation}>{arguments}</f:{operation}></s:Body></s:Envelope>"""
    code, reponse = appel(SOAP, "POST", enveloppe.encode(), "text/xml; charset=utf-8")
    assert code == statut, (code, reponse)
    return ET.fromstring(reponse)


def main():
    for suffixe in ("?wsdl", "?xsd=1"):
        code, contrat = appel(SOAP + suffixe)
        assert code == 200
        ET.fromstring(contrat)
    print("OK WSDL et XSD publies")
    rest("GET", "/terrains", 200)
    rest("GET", "/reservations", 200)
    terrain = dict(nom="Terrain de verification", type="5v5", prixHoraire=41.125, actif=True)
    t = rest("POST", "/terrains", 201, terrain)["id"]
    chemin = f"/terrains/{t}"
    ids = []
    try:
        assert rest("GET", chemin, 200)["prixHoraire"] == 41.125
        assert rest("PUT", chemin, 200, dict(terrain, prixHoraire=40))["prixHoraire"] == 40
        rest("POST", "/terrains", 400, dict(terrain, prixHoraire=0))
        rest("GET", "/terrains/999999", 404)
        print("OK CRUD terrains, 400, 404")
        slot = dict(terrainId=t, date="2027-03-09", heureDebut="18:00", duree=2)
        devis = soap("calculerPrix", dict(terrainId=t, duree=2))
        assert float(devis.findtext(".//prixTotal")) == 80
        assert soap("verifierDisponibilite", slot).findtext(".//return") == "true"
        fault = soap("calculerPrix", dict(terrainId=t, duree=5), 500)
        assert fault.findtext(".//faultstring")
        r = dict(slot, nomClient="Équipe test", prixTotal=1)
        id_r = rest("POST", "/reservations", 201, r)["id"]
        ids.append(id_r)
        route = f"/reservations/{id_r}"
        assert rest("GET", route, 200)["prixTotal"] == 80
        assert soap("verifierDisponibilite", slot).findtext(".//return") == "false"
        assert rest("PUT", route, 200, dict(r, duree=3))["prixTotal"] == 120
        rest("POST", "/reservations", 409, dict(r, heureDebut="20:00"))
        rest("POST", "/reservations", 400, dict(r, heureDebut="23:00"))
        rest("DELETE", chemin, 409)
        rest("DELETE", route, 204)
        ids.remove(id_r)
        rest("GET", route, 404)
        print("OK SOAP devis, disponibilite et Fault ; CRUD reservation, prix recalcule, conflits")
        def tenter():
            return appel(REST + "/reservations", "POST", json.dumps(r).encode())
        with ThreadPoolExecutor(max_workers=2) as pool:
            reponses = list(pool.map(lambda _: tenter(), range(2)))
        ids.extend(json.loads(body)["id"] for code, body in reponses if code == 201)
        assert sorted(code for code, _ in reponses) == [201, 409], reponses
        print("OK conflit concurrent : 201 et 409")
    finally:
        for id_r in ids:
            rest("DELETE", f"/reservations/{id_r}", 204)
        rest("DELETE", chemin, 204)
    rest("GET", chemin, 404)


if __name__ == "__main__":
    main()
