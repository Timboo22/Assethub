package de.musterschule.assethub.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.model.Mitarbeiter;
import de.musterschule.assethub.model.Monitor;
import de.musterschule.assethub.model.Notebook;

/** Tests des Praktikanten, ergaenzt um die Tickets 1-4, Arbeitsblatt 3 und den Charakterisierungstest. */
class StatusberichtTest {

    private static final LocalDate BERICHTSTAG = LocalDate.of(2026, 11, 15);

    @Test
    void wartungWirdAngezeigt() {
        Statusbericht b = new Statusbericht(List.of(AssetFactory.ausZeile(
                "DRUCKER;DR-1;Testdrucker;2024-01-01;100.00;T1;false;2026-03-01")));
        List<String> erg = b.erstellen(LocalDate.of(2026, 11, 15), 30);
        assertTrue(erg.contains("  DR-1 Testdrucker: seit 75 Tagen ueberfaellig"));
    }

    @Test
    void ausleiheWirdAngezeigt() {
        Notebook nb = (Notebook) AssetFactory.ausZeile(
                "NOTEBOOK;NB-1;Testbook;2025-01-01;1000.00;8;SN-1;2026-08-01");
        nb.ausleihenAn(new Mitarbeiter("P-1", "Test", "IT"), 10);
        Statusbericht b = new Statusbericht(List.of(nb));
        List<String> erg = b.erstellen(LocalDate.of(2026, 9, 21), 30);
        assertTrue(erg.contains("  NB-1 Testbook bei Test: 10 Tage, Gebuehr 3,00 EUR"));
    }

    // Ticket 1: nicht verliehenes Notebook darf nicht zum Abbruch fuehren
    @Test
    void ticket1_nichtVerliehenesNotebook() {
        Statusbericht b = new Statusbericht(List.of(AssetFactory.ausZeile(
                "NOTEBOOK;NB-2;Lagergeraet;2025-01-01;1000.00;8;SN-2;2026-08-01")));
        assertDoesNotThrow(() -> b.erstellen(BERICHTSTAG, 30));
    }

    // Ticket 2: Server mit faelliger Wartung fehlt im Bericht
    @Test
    void ticket2_serverWartung() {
        Statusbericht b = new Statusbericht(List.of(AssetFactory.ausZeile(
                "SERVER;SV-1;Testserver;2023-01-01;3000.00;1;2;2026-07-01")));
        List<String> erg = b.erstellen(BERICHTSTAG, 30);
        assertTrue(erg.contains("  SV-1 Testserver: seit 45 Tagen ueberfaellig"), erg.toString());
    }

    // Ticket 3: Wartung genau am letzten Tag des Vorlaufs fehlt
    @Test
    void ticket3_wartungAmLetztenTagDesVorlaufs() {
        Statusbericht b = new Statusbericht(List.of(AssetFactory.ausZeile(
                "DRUCKER;DR-2;Grenzfall;2024-01-01;100.00;T1;false;2026-06-15")));
        List<String> erg = b.erstellen(BERICHTSTAG, 30);
        assertTrue(erg.contains("  DR-2 Grenzfall: in 30 Tagen"), erg.toString());
    }

    // Ticket 4 (Arbeitsblatt 2): Summe ohne Rundungsfehler, deutsches Format
    @Test
    void ticket4_summeOhneRundungsfehler() {
        Notebook nb1 = (Notebook) AssetFactory.ausZeile(
                "NOTEBOOK;NB-1;Testbook 1;2025-01-01;1000.00;8;SN-1;2026-08-01");
        Notebook nb2 = (Notebook) AssetFactory.ausZeile(
                "NOTEBOOK;NB-2;Testbook 2;2025-01-01;1000.00;8;SN-2;2026-08-01");
        nb1.ausleihenAn(new Mitarbeiter("P-1", "Test", "IT"), 10);
        nb2.ausleihenAn(new Mitarbeiter("P-1", "Test", "IT"), 10);
        Statusbericht b = new Statusbericht(List.of(nb1, nb2));
        List<String> erg = b.erstellen(LocalDate.of(2026, 9, 14), 30);
        assertEquals("Summe Gebuehren: 1,80 EUR", erg.get(erg.size() - 1));
    }

    // Arbeitsblatt 3: Grenzwerte der Mahngebuehr (Woche 6: Grenzwertanalyse)
    @Test
    void ab3_gebuehrGrenzwerte() {
        assertEquals(new BigDecimal("0.30"), Statusbericht.gebuehrFuer(1));
        assertEquals(new BigDecimal("14.70"), Statusbericht.gebuehrFuer(49));
        assertEquals(new BigDecimal("15.00"), Statusbericht.gebuehrFuer(50));
        assertEquals(new BigDecimal("15.00"), Statusbericht.gebuehrFuer(51));
    }

    // Arbeitsblatt 3: Monitor wird genauso behandelt wie ein Notebook
    @Test
    void ab3_monitorAusleiheWirdAngezeigt() {
        Monitor mo = (Monitor) AssetFactory.ausZeile("MONITOR;MO-1;Testmonitor;2024-01-01;200.00;24");
        mo.ausleihenAn(new Mitarbeiter("P-1", "Test", "IT"), 10);
        List<String> erg = new Statusbericht(List.of(mo)).erstellen(LocalDate.of(2026, 9, 21), 30);
        assertTrue(erg.contains("  MO-1 Testmonitor bei Test: 10 Tage, Gebuehr 3,00 EUR"), erg.toString());
    }

    /**
     * Charakterisierungstest: haelt den HEUTIGEN Bericht zum Bestand der
     * Demo fest. Er schuetzt den Umbau ab Schritt D5: Jede Abweichung
     * faellt sofort auf. Arbeitsblatt 2 (Ticket 4) hat die Summenzeile
     * BEWUSST geaendert: vorher 34.199999999999996 EUR.
     */
    @Test
    void charakterisierung_gesamterBericht() {
        Statusbericht b = new Statusbericht(Testbestand.wieInDerDemo());
        assertEquals(List.of(
                "STATUSBERICHT zum 2026-11-15",
                "",
                "Faellige Wartungen (Vorlauf 30 Tage):",
                "  NB-200 Lenovo ThinkPad T14: seit 259 Tagen ueberfaellig",
                "  NB-201 Dell Latitude 5440: seit 75 Tagen ueberfaellig",
                "  DR-400 HP LaserJet M404: seit 61 Tagen ueberfaellig",
                "  DR-401 Brother MFC-L8900: in 16 Tagen",
                "  DR-402 Kyocera ECOSYS P2040: in 30 Tagen",
                "  SV-500 Dell PowerEdge R450: seit 45 Tagen ueberfaellig",
                "",
                "Ueberfaellige Ausleihen:",
                "  NB-200 Lenovo ThinkPad T14 bei Anna Berger: 46 Tage, Gebuehr 13,80 EUR",
                "  NB-201 Dell Latitude 5440 bei Jonas Weber: 61 Tage, Gebuehr 15,00 EUR",
                "  MO-300 Dell P2723DE bei Anna Berger: 18 Tage, Gebuehr 5,40 EUR",
                "",
                "Summe Gebuehren: 34,20 EUR"),
                b.erstellen(BERICHTSTAG, 30));
    }
}
