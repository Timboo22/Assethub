package de.musterschule.assethub.factory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.model.Drucker;
import de.musterschule.assethub.model.Notebook;

/**
 * Musterloesung Arbeitsblatt 2: AssetFactory.ausZeile(...)
 * Gueltige Zeilen je Geraetetyp, ungueltige Zeilen je Fehlerart.
 */
class AssetFactoryTest {

    // Trennzeichen der CSV-Quelle ist | , weil die Zeilen selbst ; enthalten
    @ParameterizedTest(name = "{1} aus Zeile {0}")
    @CsvSource(delimiter = '|', value = {
        "NOTEBOOK;NB-200;Lenovo ThinkPad T14;2024-03-01;1199.00;16;SN-T14-200;2025-03-01 | Notebook",
        "MONITOR;MO-300;Dell P2723DE;2022-05-10;329.00;27                                | Monitor",
        "DRUCKER;DR-400;HP LaserJet M404;2021-11-02;289.00;CF259X;false;2026-03-15         | Drucker",
        "SERVER;SV-500;Dell PowerEdge R650;2022-01-20;6400.00;1;2;2026-06-30               | Server",
        "monitor;MO-301;LG 27UL500;2023-01-10;249.00;27                                  | Monitor"
    })
    void gueltigeZeileErzeugtPassendenTyp(String zeile, String klasse) {
        Asset a = AssetFactory.ausZeile(zeile);
        assertEquals(klasse, a.getClass().getSimpleName());
    }

    @Test
    void alleFelderEinesNotebooksWerdenUebernommen() {
        Asset a = AssetFactory.ausZeile(
                "NOTEBOOK; NB-200 ;Lenovo ThinkPad T14;2024-03-01;1199.00;16;SN-T14-200;2025-03-01");

        Notebook nb = assertInstanceOf(Notebook.class, a);
        assertEquals("NB-200", nb.getInventarnr());          // Leerzeichen entfernt
        assertEquals(LocalDate.of(2024, 3, 1), nb.getKaufdatum());
        assertEquals(new BigDecimal("1199.00"), nb.getKaufpreis());
        assertEquals(16, nb.getRamGb());
        assertEquals(LocalDate.of(2025, 3, 1), nb.letzteWartung());
    }

    @ParameterizedTest(name = "abgelehnt: {0}")
    @ValueSource(strings = {
        "BEAMER;BE-1;Epson EB-X49;2024-01-01;600.00",                              // unbekannter Typ
        "",                                                                        // leere Zeile
        "MONITOR;MO-301;LG 27UL500;2023-01-10;249.00",                             // Spalte fehlt
        "NOTEBOOK;NB-299;HP ProBook;2024-02-01;899.00;16;SN-1;2025-02-01;zuviel",  // Spalte zu viel
        "MONITOR;MO-302;LG 27UL500;2023-13-10;249.00;27",                          // Monat 13
        "MONITOR;MO-303;LG 27UL500;10.01.2023;249.00;27",                          // deutsches Datum
        "MONITOR;MO-304;LG 27UL500;2023-01-10;249,00;27",                          // Dezimalkomma
        "SERVER;SV-501;Fujitsu RX2540;2022-01-20;5100.00;zwei;2;2026-06-30"        // Text statt Zahl
    })
    void ungueltigeZeileWirdAbgelehnt(String zeile) {
        assertThrows(IllegalArgumentException.class, () -> AssetFactory.ausZeile(zeile));
    }

    @Test
    void fehlermeldungNenntUrsacheUndZeile() {
        String zeile = "MONITOR;MO-302;LG 27UL500;2023-13-10;249.00;27";

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> AssetFactory.ausZeile(zeile));

        assertEquals("Ungueltiger Wert in Zeile: " + zeile, e.getMessage());
        assertInstanceOf(DateTimeParseException.class, e.getCause());
    }

    @ParameterizedTest(name = "farbdruck={0} -> {1}")
    @CsvSource({"true, true", "false, false", "TRUE, true", "' false ', false"})
    void farbdruckWirdKorrektGelesen(String text, boolean erwartet) {
        Drucker d = (Drucker) AssetFactory.ausZeile(
                "DRUCKER;DR-400;HP LaserJet M404;2021-11-02;289.00;CF259X;" + text + ";2026-03-15");
        assertEquals(erwartet, d.isFarbdruck());
    }

    // Dieser Test hat den Fehler gefunden: "ja" wurde still zu false
    @ParameterizedTest(name = "farbdruck={0} wird abgelehnt")
    @ValueSource(strings = {"ja", "nein", "1", ""})
    void farbdruckAkzeptiertNurTrueOderFalse(String text) {
        String zeile = "DRUCKER;DR-401;Brother HL-L8360;2023-04-01;499.00;TN-421;" + text + ";2026-04-01";

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> AssetFactory.ausZeile(zeile));

        assertTrue(e.getMessage().startsWith("Ungueltiger Wahrheitswert"));
    }

    @Test
    void leerzeichenUmDieFelderSindErlaubt() {
        Drucker d = (Drucker) AssetFactory.ausZeile(
                " DRUCKER ; DR-402 ; Kyocera ; 2024-01-15 ; 399.00 ; TK-5240 ; false ; 2026-01-15 ");
        assertFalse(d.isFarbdruck());
        assertEquals("DR-402", d.getInventarnr());
    }
}
