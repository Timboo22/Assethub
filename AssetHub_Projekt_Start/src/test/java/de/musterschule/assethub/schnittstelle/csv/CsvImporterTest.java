package de.musterschule.assethub.schnittstelle.csv;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.musterschule.assethub.dao.fabrik.InMemoryDaoFactory;
import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.schnittstelle.ImportErgebnis;
import de.musterschule.assethub.service.AssetHubFassade;

/**
 * Woche 7, Teil D: CSV-Import und -Export. Kein Test liest eine echte
 * Datei - StringReader/StringWriter ersetzen die Datei (vgl. Fake in
 * Woche 6).
 */
class CsvImporterTest {

    private AssetHubFassade hub;
    private CsvImporter importer;

    @BeforeEach
    void neuerBestand() {
        hub = new AssetHubFassade(new InMemoryDaoFactory());
        importer = new CsvImporter(hub);
    }

    @Test
    void gueltigeZeilenWerdenErfasst() throws Exception {
        String csv = """
                # Kommentar
                NOTEBOOK;NB-200;Lenovo ThinkPad T14;2024-03-01;1199.00;16;SN-T14-200;2025-03-01

                MONITOR;MO-301;"Samsung 32"" Curved";2024-11-04;389.00;32
                """;
        ImportErgebnis e = importer.importieren(new StringReader(csv));

        assertTrue(e.fehlerfrei());
        assertEquals(2, e.importiert().size());
        assertEquals("Samsung 32\" Curved", hub.findeAsset("MO-301").getBezeichnung());
    }

    @Test
    void fehlerhafteZeileBrichtImportNichtAb() throws Exception {
        String csv = """
                MONITOR;MO-300;Dell P2723DE;2022-05-10;329.00;27
                MONITOR;MO-310;LG 27UL500;10.01.2023;249.00;27
                MONITOR;MO-312;Eizo FlexScan EV2490;2024-04-02;419.00;23.8
                """;
        ImportErgebnis e = importer.importieren(new StringReader(csv));

        assertEquals(2, e.importiert().size());
        assertEquals(List.of("Zeile 2: Ungueltiger Wert in Zeile: "
                + "MONITOR;MO-310;LG 27UL500;10.01.2023;249.00;27"), e.fehler());
    }

    @Test
    void geraetOhneDaoWirdAlsFehlerGemeldet() throws Exception {
        ImportErgebnis e = importer.importieren(new StringReader(
                "SERVER;SV-500;Dell PowerEdge R650;2022-01-20;6400.00;1;2;2026-06-30\n"));

        assertEquals(List.of("Zeile 1: Fuer Server gibt es noch kein DAO"), e.fehler());
    }

    @Test
    void exportUndImportErgebenDieselbenDaten() throws Exception {
        importer.importieren(new StringReader("""
                NOTEBOOK;NB-202;"HP EliteBook 840; mit Dock";2025-02-10;1349.00;32;SN-HP-202;2026-02-10
                MONITOR;MO-301;"Samsung 32"" Curved";2024-11-04;389.00;32
                DRUCKER;DR-401;Brother MFC-L8900;2023-06-20;649.00;TN-423;true;2026-06-01
                """));
        List<Asset> vorher = hub.alleAssets();

        StringWriter datei = new StringWriter();
        new CsvExporter().exportieren(vorher, datei);
        AssetHubFassade zweiterHub = new AssetHubFassade(new InMemoryDaoFactory());
        new CsvImporter(zweiterHub).importieren(new StringReader(datei.toString()));
        List<Asset> nachher = zweiterHub.alleAssets();

        // equals vergleicht nur die Inventarnummer (Woche 1) - darum
        // zusaetzlich jede Zeile mit ALLEN Feldern vergleichen
        assertEquals(vorher, nachher);
        assertEquals(vorher.stream().map(AssetFactory::zuZeile).toList(),
                nachher.stream().map(AssetFactory::zuZeile).toList());
    }

    // -------------------------------------------------------------
    // Musterloesung Arbeitsblatt 1: Datei aus Excel ("CSV UTF-8")
    // -------------------------------------------------------------
    @Test
    void byteOrderMarkVonExcelWirdIgnoriert() throws Exception {
        ImportErgebnis e = importer.importieren(new StringReader(
                "\uFEFFNOTEBOOK;NB-220;Fujitsu Lifebook U7;2025-05-05;1049.00;16;SN-FU-220;2026-05-05\n"));

        assertTrue(e.fehlerfrei(), () -> e.fehler().toString());
        assertEquals("NB-220", e.importiert().get(0).getInventarnr());
    }

    @Test
    void windowsZeilenendenWerdenAkzeptiert() throws Exception {
        ImportErgebnis e = importer.importieren(new StringReader(
                "MONITOR;MO-320;\"BenQ 27\"\" GW2790\";2025-05-05;159.00;27\r\n"
                + "MONITOR;MO-321;BenQ GW2490;2025-05-05;119.00;24\r\n"));

        // readLine() entfernt \r\n vollstaendig - sonst waere "24\r" keine Zahl
        assertTrue(e.fehlerfrei(), () -> e.fehler().toString());
        assertEquals(2, e.importiert().size());
    }
}
