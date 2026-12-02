package de.musterschule.assethub.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Ausleihregeln (Woche 6, Schritt D3):
 *   Leihdauer 1 bis 90 Tage, nur verfuegbare Geraete.
 * Aequivalenzklassen der Leihdauer: unter 1 | 1 bis 90 | ueber 90
 */
class AusleihenTest {

    private Notebook nb;
    private Mitarbeiter mia;

    // Vor JEDEM Test ein frisches Notebook: kein Test erbt den
    // Zustand eines anderen (Tests muessen unabhaengig sein)
    @BeforeEach
    void neuesNotebook() {
        nb = new Notebook("NB-1", "Testgeraet", LocalDate.of(2025, 9, 1),
                new BigDecimal("1200.00"), 16, "SN-1", LocalDate.of(2026, 1, 1));
        mia = new Mitarbeiter("P-017", "Mia Schulz", "Vertrieb");
    }

    @ParameterizedTest(name = "{0} Tage sind erlaubt")
    @ValueSource(ints = {1, 45, 90})
    void gueltigeLeihdauerWirdAngenommen(int tage) {
        nb.ausleihenAn(mia, tage);

        assertFalse(nb.istVerfuegbar());
        assertEquals(Optional.of(mia), nb.aktuellerNutzer());
        assertEquals(Optional.of(Asset.STICHTAG.plusDays(tage)), nb.rueckgabeDatum());
    }

    @ParameterizedTest(name = "{0} Tage werden abgelehnt")
    @ValueSource(ints = {-5, 0, 91, 365})
    void ungueltigeLeihdauerWirdAbgelehnt(int tage) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> nb.ausleihenAn(mia, tage));

        assertEquals("Leihdauer muss zwischen 1 und 90 Tagen liegen", e.getMessage());
        assertTrue(nb.istVerfuegbar(), "abgelehnte Ausleihe darf nichts veraendern");
    }

    @Test
    void verliehenesGeraetKannNichtNochmalVerliehenWerden() {
        nb.ausleihenAn(mia, 14);
        Mitarbeiter tom = new Mitarbeiter("P-022", "Tom Berg", "IT");

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> nb.ausleihenAn(tom, 7));

        assertEquals("Geraet ist bereits an Mia Schulz verliehen", e.getMessage());
        assertEquals(Optional.of(mia), nb.aktuellerNutzer());
    }

    @Test
    void nachDerRueckgabeIstDasGeraetWiederVerfuegbar() {
        nb.ausleihenAn(mia, 14);
        nb.zurueckgeben();

        assertTrue(nb.istVerfuegbar());
        assertEquals(Optional.empty(), nb.rueckgabeDatum());
    }
}
