import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.io.StringWriter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;

import org.junit.jupiter.api.Test;

import de.musterschule.assethub.dao.fabrik.InMemoryDaoFactory;
import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.schnittstelle.CsvFormat;
import de.musterschule.assethub.schnittstelle.ImportErgebnis;
import de.musterschule.assethub.schnittstelle.csv.CsvExporter;
import de.musterschule.assethub.schnittstelle.csv.CsvImporter;
import de.musterschule.assethub.schnittstelle.rest.AssetHubServer;
import de.musterschule.assethub.service.AssetHubFassade;

/*
 * Abnahmetest Woche 7 (LF 11a) - wird von der Lehrkraft gestellt.
 *
 * Kopieren Sie diese Datei nach src/test/java (ohne Paket) und starten
 * Sie "Test Project". Alle fuenf Tests muessen gruen sein. Geprueft
 * wird der Stand nach Teil D der Anleitung (AB 1 eingeschlossen).
 */
class AbnahmeW7Test {

    @Test
    void a1_semikolonUndAnfuehrungszeichenUeberstehenDieRundreise() {
        List<String> felder = List.of("HP EliteBook 840; mit Dock", "Samsung 32\" Curved");
        assertEquals(felder, CsvFormat.zerlegen(CsvFormat.verbinden(felder)));
    }

    @Test
    void a2_exportiertesInventarIstWiederImportierbar() throws Exception {
        AssetHubFassade hub = new AssetHubFassade(new InMemoryDaoFactory());
        hub.erfassen("NOTEBOOK;NB-202;\"HP EliteBook 840; mit Dock\";2025-02-10;1349.00;32;SN-HP-202;2026-02-10");
        StringWriter csv = new StringWriter();
        new CsvExporter().exportieren(hub.alleAssets(), csv);

        AssetHubFassade neu = new AssetHubFassade(new InMemoryDaoFactory());
        ImportErgebnis e = new CsvImporter(neu).importieren(new StringReader(csv.toString()));

        assertTrue(e.fehlerfrei(), () -> e.fehler().toString());
        assertEquals(AssetFactory.zuZeile(hub.findeAsset("NB-202")), AssetFactory.zuZeile(neu.findeAsset("NB-202")));
    }

    @Test
    void a3_fehlerhafteZeileWirdMitZeilennummerGemeldet() throws Exception {
        ImportErgebnis e = new CsvImporter(new AssetHubFassade(new InMemoryDaoFactory()))
                .importieren(new StringReader("MONITOR;MO-1;A;2024-01-01;99.00;24\nMONITOR;MO-2;B;01.01.2024;99.00;24\n"));

        assertEquals(1, e.importiert().size());
        assertTrue(e.fehler().get(0).startsWith("Zeile 2:"), e.fehler().toString());
    }

    @Test
    void a4_excelDateiMitBomWirdGelesen() throws Exception {
        ImportErgebnis e = new CsvImporter(new AssetHubFassade(new InMemoryDaoFactory()))
                .importieren(new StringReader("﻿MONITOR;MO-1;A;2024-01-01;99.00;24\r\n"));

        assertTrue(e.fehlerfrei(), "Arbeitsblatt 1: " + e.fehler());
    }

    @Test
    void a5_restSchnittstelleLiefertStatuscodes() throws Exception {
        AssetHubFassade hub = new AssetHubFassade(new InMemoryDaoFactory());
        hub.erfassen("MONITOR;MO-300;Dell P2723DE;2022-05-10;329.00;27");
        AssetHubServer server = new AssetHubServer(hub);
        String basis = "http://localhost:" + server.starten(0) + AssetHubServer.BASIS;
        try {
            HttpClient c = HttpClient.newHttpClient();
            assertEquals(200, c.send(HttpRequest.newBuilder(URI.create(basis + "/MO-300")).build(),
                    HttpResponse.BodyHandlers.ofString()).statusCode());
            assertEquals(404, c.send(HttpRequest.newBuilder(URI.create(basis + "/MO-999")).build(),
                    HttpResponse.BodyHandlers.ofString()).statusCode());
            assertEquals(409, c.send(HttpRequest.newBuilder(URI.create(basis))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString("""
                            {"typ":"MONITOR","inventarnr":"MO-300","bezeichnung":"x",
                             "kaufdatum":"2024-01-01","kaufpreis":1.00,"zoll":24}"""))
                    .build(), HttpResponse.BodyHandlers.ofString()).statusCode());
        } finally {
            server.stoppen();
        }
    }
}
