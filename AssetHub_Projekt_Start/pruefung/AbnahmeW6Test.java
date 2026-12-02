import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.model.Mitarbeiter;
import de.musterschule.assethub.model.Monitor;
import de.musterschule.assethub.model.Notebook;

/*
 * Abnahmetest Woche 6 (LF 11a) - wird von der Lehrkraft gestellt.
 *
 * Kopieren Sie diese Datei nach src/test/java (ohne Paket) und starten
 * Sie "Test Project". Alle vier Tests muessen gruen sein. Sie pruefen,
 * ob die drei in Woche 6 gefundenen Fehler behoben sind.
 */
class AbnahmeW6Test {

    @Test
    void a1_restwertBeiKaufNachDemStichtag() {
        Notebook nb = new Notebook("NB-1", "x", Asset.STICHTAG.plusDays(10),
                new BigDecimal("999.00"), 8, "SN", Asset.STICHTAG);
        assertEquals(new BigDecimal("999.00"), nb.berechneRestwert(),
                "Teil D: Restwert darf nie ueber dem Kaufpreis liegen");
    }

    @Test
    void a2_farbdruckNurTrueOderFalse() {
        assertThrows(IllegalArgumentException.class,
                () -> AssetFactory.ausZeile("DRUCKER;DR-1;x;2024-01-01;100.00;T;ja;2026-01-01"),
                "Arbeitsblatt 2: 'ja' darf nicht still zu false werden");
    }

    @Test
    void a3_ausleiheOhneMitarbeiter() {
        Monitor m = new Monitor("MO-1", "x", LocalDate.of(2024, 1, 1),
                new BigDecimal("200.00"), new BigDecimal("24"));
        assertThrows(IllegalArgumentException.class, () -> m.ausleihenAn(null, 7),
                "Arbeitsblatt 3: Ausleihe ohne Mitarbeiter muss abgelehnt werden");
        assertTrue(m.istVerfuegbar(), "Arbeitsblatt 3: Geraet muss verfuegbar bleiben");
    }

    @Test
    void a4_bestehendeRegelnGeltenWeiter() {
        Monitor m = new Monitor("MO-2", "x", LocalDate.of(2024, 1, 1),
                new BigDecimal("200.00"), new BigDecimal("24"));
        m.ausleihenAn(new Mitarbeiter("P-1", "Test", "IT"), 90);
        assertEquals(Asset.STICHTAG.plusDays(90), m.rueckgabeDatum().orElseThrow());
        assertThrows(IllegalStateException.class,
                () -> m.ausleihenAn(new Mitarbeiter("P-2", "Test2", "IT"), 1));
    }
}
