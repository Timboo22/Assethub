package de.musterschule.assethub.schnittstelle.xml;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.factory.AssetTyp;
import de.musterschule.assethub.factory.Feld;
import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.schnittstelle.ImportErgebnis;
import de.musterschule.assethub.service.AssetHubFassade;

/**
 * Woche 7, Musterloesung Arbeitsblatt 2: XML-Import mit DOM.
 *
 * Ist die Datei kein wohlgeformtes XML, scheitert der GANZE Import
 * (IOException) - anders als bei CSV gibt es dann keine "Zeilen", die
 * man einzeln pruefen koennte. Fehler in einzelnen <asset>-Elementen
 * werden dagegen wie bei CSV gesammelt.
 *
 * Zusatzaufgabe Z1: Der Parser ist gegen XXE-Angriffe gehaertet.
 */
public class XmlImporter {

    private final AssetHubFassade fassade;

    public XmlImporter(AssetHubFassade fassade) {
        this.fassade = fassade;
    }

    public ImportErgebnis importieren(InputStream quelle) throws IOException {
        Document doc;
        try {
            doc = sichererParser().parse(quelle);
        } catch (SAXException e) {
            throw new IOException("Keine gueltige XML-Datei: " + e.getMessage(), e);
        }
        Element wurzel = doc.getDocumentElement();
        if (!wurzel.getTagName().equals("inventar")) {
            throw new IOException("Wurzelelement <inventar> erwartet, gefunden: <"
                    + wurzel.getTagName() + ">");
        }

        List<Asset> importiert = new ArrayList<>();
        List<String> fehler = new ArrayList<>();
        NodeList assets = wurzel.getElementsByTagName("asset");
        for (int i = 0; i < assets.getLength(); i++) {
            Element e = (Element) assets.item(i);
            try {
                AssetTyp typ = AssetFactory.typAus(e.getAttribute("typ"));
                List<String> werte = new ArrayList<>();
                for (Feld f : typ.felder()) {
                    werte.add(text(e, f.name()));
                }
                importiert.add(fassade.erfassen(AssetFactory.ausWerten(typ, werte)));
            } catch (IllegalArgumentException | UnsupportedOperationException ex) {
                fehler.add("Asset " + (i + 1) + ": " + ex.getMessage());
            }
        }
        return new ImportErgebnis(importiert, fehler);
    }

    public ImportErgebnis importieren(Path datei) throws IOException {
        try (InputStream in = Files.newInputStream(datei)) {
            return importieren(in);
        }
    }

    private static String text(Element asset, String name) {
        NodeList treffer = asset.getElementsByTagName(name);
        if (treffer.getLength() == 0) {
            throw new IllegalArgumentException("Element <" + name + "> fehlt");
        }
        return treffer.item(0).getTextContent();
    }

    /**
     * Zusatzaufgabe Z1: Standardmaessig loest ein Java-XML-Parser
     * externe Entitaeten auf - eine praeparierte Datei kann so beliebige
     * Dateien des Servers einlesen (XXE, OWASP Top 10). Eine
     * DOCTYPE-Deklaration braucht AssetHub nie, also wird sie verboten.
     */
    static DocumentBuilder sichererParser() throws IOException {
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            f.setXIncludeAware(false);
            f.setExpandEntityReferences(false);
            return f.newDocumentBuilder();
        } catch (ParserConfigurationException e) {
            throw new IOException("XML-Parser nicht verfuegbar", e);
        }
    }
}
