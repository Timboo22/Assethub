package de.musterschule.assethub.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Musterloesung Arbeitsblatt 5 (Erweiterung): Default-Methoden von
 * Wartbar. Drucker: Intervall 6 Monate. Stichtag 01.09.2026.
 * Grenze: naechste Wartung GENAU am Stichtag gilt als faellig.
 */
class WartungTest {

    @ParameterizedTest(name = "letzte Wartung {0} -> faellig: {1}")
    @CsvSource({
        "2026-02-28, true",    // naechste Wartung 28.08. - vor dem Stichtag
        "2026-03-01, true",    // naechste Wartung 01.09. - genau am Stichtag (Grenze)
        "2026-03-02, false",   // naechste Wartung 02.09. - einen Tag danach
        "2026-08-31, false"    // gerade erst gewartet
    })
    void druckerWartungFaelligAmStichtag(LocalDate letzteWartung, boolean faellig) {
        Drucker d = new Drucker("DR-400", "HP LaserJet M404", LocalDate.of(2021, 11, 2),
                new BigDecimal("289.00"), "CF259X", false, letzteWartung);

        assertEquals(faellig, d.wartungFaellig(Asset.STICHTAG));
    }

    @ParameterizedTest(name = "{0}: naechste Wartung {1}")
    @CsvSource({
        "Notebook, 2027-03-01",   // 12 Monate
        "Drucker,  2026-09-01",   // 6 Monate
        "Server,   2026-06-01"    // 3 Monate
    })
    void naechsteWartungRichtetSichNachDemIntervall(String typ, LocalDate erwartet) {
        LocalDate letzte = LocalDate.of(2026, 3, 1);
        BigDecimal preis = new BigDecimal("1000.00");
        LocalDate kauf = LocalDate.of(2024, 1, 1);
        Wartbar w = switch (typ) {
            case "Notebook" -> new Notebook("NB-1", "x", kauf, preis, 16, "SN-1", letzte);
            case "Drucker" -> new Drucker("DR-1", "x", kauf, preis, "T-1", false, letzte);
            case "Server" -> new Server("SV-1", "x", kauf, preis, 1, 2, letzte);
            default -> throw new IllegalArgumentException(typ);
        };

        assertEquals(erwartet, w.naechsteWartung());
    }
}
