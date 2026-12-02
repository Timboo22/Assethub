import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.model.Mitarbeiter;
import de.musterschule.assethub.model.Notebook;
import de.musterschule.assethub.service.Statusbericht;

/*
 * Abnahmetest Woche 8 (LF 11a) - wird von der Lehrkraft gestellt.
 *
 * Kopieren Sie diese Datei nach src/test/java (ohne Paket) und starten
 * Sie "Test Project". Alle sechs Tests muessen gruen sein. Geprueft
 * wird der Stand nach Teil D der Anleitung (Arbeitsblatt 2 eingeschlossen).
 * Test a6 liest den Quelltext - Arbeitsverzeichnis ist der Projektordner.
 */
class AbnahmeW8Test {

    private static final LocalDate TAG = LocalDate.of(2026, 11, 15);

    private static List<String> bericht(String... zeilen) {
        List<Asset> bestand = new ArrayList<>();
        for (String z : zeilen) {
            bestand.add(AssetFactory.ausZeile(z));
        }
        return new Statusbericht(bestand).erstellen(TAG, 30);
    }

    @Test
    void a1_ticket1_nichtVerliehenesGeraetBrichtNichtAb() {
        assertDoesNotThrow(() -> bericht(
                "NOTEBOOK;NB-9;Lager;2025-01-01;900.00;8;SN-9;2026-10-01",
                "MONITOR;MO-9;Lager;2025-01-01;150.00;24"));
    }

    @Test
    void a2_ticket2_serverWirdGewartet() {
        List<String> b = bericht("SERVER;SV-9;Server;2024-01-01;5000.00;2;4;2026-08-01");
        assertTrue(b.contains("  SV-9 Server: seit 14 Tagen ueberfaellig"), b.toString());
    }

    @Test
    void a3_ticket3_grenztagGehoertDazu() {
        List<String> b = bericht(
                "DRUCKER;DR-8;Am Grenztag;2024-01-01;100.00;T;false;2026-06-15",
                "DRUCKER;DR-9;Einen Tag zu spaet;2024-01-01;100.00;T;false;2026-06-16");
        assertTrue(b.contains("  DR-8 Am Grenztag: in 30 Tagen"), b.toString());
        assertFalse(b.toString().contains("DR-9"), b.toString());
    }

    @Test
    void a4_ticket4_summeIstGenau() {
        Notebook nb = (Notebook) AssetFactory.ausZeile("NOTEBOOK;NB-9;Leih;2025-01-01;900.00;8;SN-9;2026-10-01");
        nb.ausleihenAn(new Mitarbeiter("P-9", "Test", "IT"), 72);   // zurueck bis 12.11.2026
        List<String> b = new Statusbericht(List.of(nb)).erstellen(TAG, 30);
        assertEquals("Summe Gebuehren: 0,90 EUR", b.get(b.size() - 1));
    }

    @Test
    void a5_kapselung_keineOeffentlichenFelder() throws Exception {
        assertEquals(0, Statusbericht.class.getFields().length, "oeffentliches Feld in Statusbericht");
        Statusbericht.class.getConstructor(List.class);
    }

    @Test
    void a6_wartungsteilOhneTypabfrage() throws IOException {
        String quelltext = Files.readString(
                Path.of("src/main/java/de/musterschule/assethub/service/Statusbericht.java"),
                StandardCharsets.UTF_8);
        assertFalse(quelltext.contains("instanceof Drucker"), "D7: Wartbar statt instanceof Drucker");
        assertFalse(quelltext.contains("instanceof Server"), "D7: Wartbar statt instanceof Server");
        assertFalse(quelltext.contains("plusMonths("), "D7: Intervall kommt aus Wartbar.naechsteWartung()");
        assertFalse(quelltext.contains("double"), "Arbeitsblatt 2: Geldbetraege als BigDecimal");
    }
}
