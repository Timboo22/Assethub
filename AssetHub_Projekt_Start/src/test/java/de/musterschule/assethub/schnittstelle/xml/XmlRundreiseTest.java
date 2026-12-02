package de.musterschule.assethub.schnittstelle.xml;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.musterschule.assethub.dao.fabrik.InMemoryDaoFactory;
import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.schnittstelle.ImportErgebnis;
import de.musterschule.assethub.service.AssetHubFassade;

/**
 * Musterloesung Arbeitsblatt 2: XML-Export und -Import.
 */
class XmlRundreiseTest {

    private AssetHubFassade hub;

    @BeforeEach
    void bestand() {
        hub = new AssetHubFassade(new InMemoryDaoFactory());
        hub.erfassen("NOTEBOOK;NB-200;Lenovo ThinkPad T14;2024-03-01;1199.00;16;SN-T14-200;2025-03-01");
        hub.erfassen("MONITOR;MO-303;Philips <Office> & Home 24;2024-02-02;149.00;24");
        hub.erfassen("DRUCKER;DR-401;Brother MFC-L8900;2023-06-20;649.00;TN-423;true;2026-06-01");
    }

    private static InputStream text(String xml) {
        return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void sonderzeichenWerdenMaskiert() throws Exception {
        StringWriter xml = new StringWriter();
        new XmlExporter().exportieren(hub.alleAssets(), xml);

        assertTrue(xml.toString().contains(
                "<bezeichnung>Philips &lt;Office&gt; &amp; Home 24</bezeichnung>"), xml.toString());
    }

    @Test
    void exportUndImportErgebenDieselbenDaten() throws Exception {
        List<Asset> vorher = hub.alleAssets();
        StringWriter xml = new StringWriter();
        new XmlExporter().exportieren(vorher, xml);

        AssetHubFassade zweiterHub = new AssetHubFassade(new InMemoryDaoFactory());
        ImportErgebnis e = new XmlImporter(zweiterHub).importieren(text(xml.toString()));

        assertTrue(e.fehlerfrei(), () -> e.fehler().toString());
        assertEquals(vorher.stream().map(AssetFactory::zuZeile).toList(),
                zweiterHub.alleAssets().stream().map(AssetFactory::zuZeile).toList());
    }

    @Test
    void fehlendesElementWirdGemeldetRestWirdImportiert() throws Exception {
        String xml = """
                <inventar>
                  <asset typ="MONITOR"><inventarnr>MO-1</inventarnr><bezeichnung>A</bezeichnung>
                    <kaufdatum>2024-01-01</kaufdatum><kaufpreis>100.00</kaufpreis><zoll>24</zoll></asset>
                  <asset typ="MONITOR"><inventarnr>MO-2</inventarnr><bezeichnung>B</bezeichnung>
                    <kaufdatum>2024-01-01</kaufdatum><kaufpreis>100.00</kaufpreis></asset>
                </inventar>""";

        ImportErgebnis e = new XmlImporter(hub).importieren(text(xml));

        assertEquals(1, e.importiert().size());
        assertEquals(List.of("Asset 2: Element <zoll> fehlt"), e.fehler());
    }

    @Test
    void nichtWohlgeformtesXmlBrichtGanzAb() {
        String xml = "<inventar><asset typ=\"MONITOR\"><bezeichnung>Rock & Pop</bezeichnung></asset></inventar>";

        assertThrows(IOException.class, () -> new XmlImporter(hub).importieren(text(xml)));
    }
}
