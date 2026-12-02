package de.musterschule.assethub.dao.dekorierer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.model.Notebook;
import de.musterschule.assethub.testdoppel.NotebookDaoSpy;

/**
 * Musterloesung Arbeitsblatt 4: Die Dekorierer aus Woche 5 werden mit
 * einem Spy als "innerem" DAO getestet. So laesst sich pruefen, WELCHE
 * Aufrufe beim inneren DAO ankommen - und welche nicht.
 */
class DekoriererTest {

    private NotebookDaoSpy innen;
    private Notebook nb;

    @BeforeEach
    void aufbauen() {
        innen = new NotebookDaoSpy();
        nb = new Notebook("NB-200", "Lenovo ThinkPad T14", LocalDate.of(2024, 3, 1),
                new BigDecimal("1199.00"), 16, "SN-T14-200", LocalDate.of(2025, 3, 1));
        innen.speichern(nb);   // Vorbedingung: ein Notebook im Bestand
    }

    @Test
    void schreibschutzLaesstSpeichernNichtDurch() {
        SchreibgeschuetzterNotebookDao dao = new SchreibgeschuetzterNotebookDao(innen);

        assertThrows(UnsupportedOperationException.class, () -> dao.speichern(nb));

        // nur der Aufruf aus der Vorbedingung - nichts ist nach innen durchgedrungen
        assertEquals(List.of("speichern(NB-200)"), innen.getAufrufe());
    }

    @Test
    void schreibschutzLaesstLoeschenNichtDurch() {
        SchreibgeschuetzterNotebookDao dao = new SchreibgeschuetzterNotebookDao(innen);

        assertThrows(UnsupportedOperationException.class, () -> dao.loeschen("NB-200"));

        assertEquals(1, innen.findeAlle().size());
    }

    @Test
    void schreibschutzReichtLesenDurch() throws AssetNotFoundException {
        SchreibgeschuetzterNotebookDao dao = new SchreibgeschuetzterNotebookDao(innen);

        Notebook gefunden = dao.findeNachInventarnr("NB-200");

        assertSame(nb, gefunden);
        assertEquals(List.of("speichern(NB-200)", "findeNachInventarnr(NB-200)"),
                innen.getAufrufe());
    }

    @Test
    void protokollZaehltJedenAufrufUndReichtIhnDurch() throws AssetNotFoundException {
        ProtokollierenderNotebookDao dao = new ProtokollierenderNotebookDao(innen);

        dao.findeAlle();
        dao.findeNachInventarnr("NB-200");
        dao.loeschen("NB-200");

        assertEquals(3, dao.getAufrufe());
        assertEquals(4, innen.getAufrufe().size());   // 1 Vorbedingung + 3 durchgereicht
        assertTrue(innen.findeAlle().isEmpty());
    }
}
