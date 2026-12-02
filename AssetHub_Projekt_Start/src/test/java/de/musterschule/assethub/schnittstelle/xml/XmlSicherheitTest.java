package de.musterschule.assethub.schnittstelle.xml;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.xml.parsers.DocumentBuilderFactory;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.w3c.dom.Document;

import de.musterschule.assethub.dao.fabrik.InMemoryDaoFactory;
import de.musterschule.assethub.service.AssetHubFassade;

/**
 * Musterloesung Zusatzaufgabe Z1: XXE (XML External Entity).
 * Die "Geheimdatei" liegt in einem temporaeren Ordner (@TempDir).
 */
class XmlSicherheitTest {

    @TempDir
    Path ordner;

    private String angriff() throws IOException {
        Path geheim = ordner.resolve("db.properties");
        Files.writeString(geheim, "db.passwort=Geheim123");
        return """
                <?xml version="1.0"?>
                <!DOCTYPE inventar [ <!ENTITY klau SYSTEM "%s"> ]>
                <inventar><asset typ="MONITOR"><inventarnr>MO-666</inventarnr>
                  <bezeichnung>&klau;</bezeichnung><kaufdatum>2024-01-01</kaufdatum>
                  <kaufpreis>1.00</kaufpreis><zoll>24</zoll></asset></inventar>
                """.formatted(geheim.toUri());
    }

    @Test
    void ungeschuetzterParserLiestFremdeDateiEin() throws Exception {
        // So NICHT: Standardeinstellung des JDK-Parsers
        Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(new ByteArrayInputStream(angriff().getBytes(StandardCharsets.UTF_8)));

        String bezeichnung = doc.getElementsByTagName("bezeichnung").item(0).getTextContent();
        assertEquals("db.passwort=Geheim123", bezeichnung, "Angriff erfolgreich - Passwort gelesen");
    }

    @Test
    void xmlImporterLehntDoctypeAb() throws Exception {
        AssetHubFassade hub = new AssetHubFassade(new InMemoryDaoFactory());
        byte[] datei = angriff().getBytes(StandardCharsets.UTF_8);

        IOException e = assertThrows(IOException.class,
                () -> new XmlImporter(hub).importieren(new ByteArrayInputStream(datei)));

        assertTrue(e.getMessage().contains("DOCTYPE"), e.getMessage());
        assertTrue(hub.alleAssets().isEmpty());
    }
}
