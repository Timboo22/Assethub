package de.musterschule.assethub.schnittstelle.xml;

import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.factory.AssetTyp;
import de.musterschule.assethub.factory.Feld;
import de.musterschule.assethub.model.Asset;

/**
 * Woche 7, Musterloesung Arbeitsblatt 2: XML-Export mit DOM (im JDK
 * enthalten). Der Baum wird mit createElement/setTextContent aufgebaut;
 * &amp;, &lt; und &gt; maskiert der Transformer beim Schreiben selbst.
 *
 *   <inventar stichtag="2026-09-01">
 *     <asset typ="MONITOR">
 *       <inventarnr>MO-300</inventarnr>
 *       ...
 *       <restwert>131.60</restwert>
 *     </asset>
 *   </inventar>
 */
public class XmlExporter {

    public void exportieren(List<Asset> assets, Writer ziel) throws IOException {
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Element wurzel = doc.createElement("inventar");
            wurzel.setAttribute("stichtag", Asset.STICHTAG.toString());
            doc.appendChild(wurzel);

            for (Asset a : assets) {
                AssetTyp typ = AssetFactory.typVon(a);
                Element asset = doc.createElement("asset");
                asset.setAttribute("typ", typ.name());
                List<Feld> felder = typ.felder();
                List<String> werte = AssetFactory.werteVon(a);
                for (int i = 0; i < felder.size(); i++) {
                    asset.appendChild(element(doc, felder.get(i).name(), werte.get(i)));
                }
                // berechneter Wert: wird exportiert, beim Import ignoriert
                asset.appendChild(element(doc, "restwert", a.berechneRestwert().toPlainString()));
                wurzel.appendChild(asset);
            }

            Transformer t = TransformerFactory.newInstance().newTransformer();
            t.setOutputProperty(OutputKeys.INDENT, "yes");
            t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
            // Deklaration selbst schreiben: der JDK-Transformer setzt sonst
            // kein Zeilenende zwischen <?xml ...?> und <inventar>
            t.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
            ziel.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
            t.transform(new DOMSource(doc), new StreamResult(ziel));
            ziel.flush();
        } catch (ParserConfigurationException | TransformerException e) {
            throw new IOException("XML-Export fehlgeschlagen", e);
        }
    }

    public void exportieren(List<Asset> assets, Path datei) throws IOException {
        try (OutputStream out = Files.newOutputStream(datei);
             Writer w = new OutputStreamWriter(out, StandardCharsets.UTF_8)) {
            exportieren(assets, w);
        }
    }

    private static Element element(Document doc, String name, String text) {
        Element e = doc.createElement(name);
        e.setTextContent(text);
        return e;
    }
}
