package de.musterschule.assethub.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

/**
 * Erster Test (Woche 6, Schritt D1): Aufbau nach dem AAA-Muster
 * Arrange - Act - Assert.
 */
class NotebookTest {

    @Test
    void nutzungsdauerBetraegtDreiJahre() {
        // Arrange: Testobjekt anlegen
        Notebook nb = new Notebook("NB-1", "Testgeraet", LocalDate.of(2025, 9, 1),
                new BigDecimal("1200.00"), 16, "SN-1", LocalDate.of(2026, 1, 1));

        // Act: zu pruefende Methode aufrufen
        int jahre = nb.nutzungsdauerInJahren();

        // Assert: erwartetes mit tatsaechlichem Ergebnis vergleichen
        assertEquals(3, jahre);
    }
}
