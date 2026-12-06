package tn.footrent.client;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.validation.SchemaFactory;
import javax.xml.xpath.*;
import org.w3c.dom.NodeList;

public class CatalogueXml {
    private static final String[] REQUETES = {
        "/terrains/terrain/nom",
        "/terrains/terrain[normalize-space(actif)='true' or normalize-space(actif)='1']/nom",
        "/terrains/terrain[type='5v5']/nom",
        "/terrains/terrain[prixHoraire < 50]/nom"
    };

    public void valider(byte[] xml) throws Exception {
        SchemaFactory usine = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        usine.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        usine.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        var validateur = usine.newSchema(getClass().getResource("/xml/terrains.xsd")).newValidator();
        validateur.validate(new DOMSource(lire(xml)));
    }

    private org.w3c.dom.Document lire(byte[] xml) throws Exception {
        var usine = DocumentBuilderFactory.newInstance();
        usine.setNamespaceAware(true);
        usine.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        usine.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        usine.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        return usine.newDocumentBuilder().parse(new ByteArrayInputStream(xml));
    }

    public List<String> chercher(byte[] xml, int choix) throws Exception {
        XPathExpression requete = XPathFactory.newInstance().newXPath().compile(REQUETES[choix]);
        NodeList noeuds = (NodeList) requete.evaluate(lire(xml), XPathConstants.NODESET);
        List<String> noms = new ArrayList<>();
        for (int i = 0; i < noeuds.getLength(); i++) noms.add(noeuds.item(i).getTextContent());
        return noms;
    }
}