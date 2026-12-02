package de.musterschule.assethub.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Restwertberechnung (Woche 6, Schritt D2): Aequivalenzklassen und
 * Grenzwerte fuer ein Notebook (Nutzungsdauer 3 Jahre = 36 Monate,
 * Kaufpreis 1200,00 EUR). Das Alter wird relativ zum festen Stichtag
 * 01.09.2026 angegeben, damit die Tests an jedem Tag gleich laufen.
 */
class RestwertTest {

    private static final BigDecimal KAUFPREIS = new BigDecimal("1200.00");

    private static Notebook notebookGekauftAm(LocalDate kaufdatum) {
        return new Notebook("NB-1", "Testgeraet", kaufdatum, KAUFPREIS,
                16, "SN-1", kaufdatum);
    }

    @ParameterizedTest(name = "{0} Monate alt -> {1} EUR")
    @CsvSource({
        "0,   1200.00",   // Grenze: am Stichtag gekauft
        "1,   1166.67",   // knapp ueber der Grenze, Rundung HALF_UP
        "18,  600.00",    // Repraesentant: mitten in der Nutzungsdauer
        "35,  33.33",     // letzter Monat vor dem Ende
        "36,  0.00",      // Grenze: Nutzungsdauer genau erreicht
        "37,  0.00",      // knapp darueber
        "120, 0.00"       // Repraesentant: weit darueber
    })
    void restwertWirdLinearAbgeschrieben(long monateAlt, BigDecimal erwartet) {
        Notebook nb = notebookGekauftAm(Asset.STICHTAG.minusMonths(monateAlt));
        assertEquals(erwartet, nb.berechneRestwert());
    }

    @Test
    void kaufdatumNachDemStichtagErgibtVollenKaufpreis() {
        Notebook nb = notebookGekauftAm(Asset.STICHTAG.plusMonths(1));
        assertEquals(KAUFPREIS, nb.berechneRestwert());
    }
}
