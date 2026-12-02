package de.musterschule.assethub.dao.dekorierer;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import de.musterschule.assethub.dao.NotebookDao;
import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.model.Notebook;

/**
 * Musterloesung Arbeitsblatt 6 (Erweiterung): dieselben Pruefungen wie in
 * DekoriererTest - aber das Testdoppel erzeugt Mockito zur Laufzeit.
 * Kein eigener Spy noetig.
 */
class DekoriererMockitoTest {

    private final Notebook nb = new Notebook("NB-200", "Lenovo ThinkPad T14",
            LocalDate.of(2024, 3, 1), new BigDecimal("1199.00"), 16, "SN-T14-200",
            LocalDate.of(2025, 3, 1));

    @Test
    void schreibschutzLaesstSpeichernNichtDurch() {
        NotebookDao innen = mock(NotebookDao.class);
        SchreibgeschuetzterNotebookDao dao = new SchreibgeschuetzterNotebookDao(innen);

        assertThrows(UnsupportedOperationException.class, () -> dao.speichern(nb));

        verify(innen, never()).speichern(any());
    }

    @Test
    void schreibschutzReichtLesenDurch() throws AssetNotFoundException {
        NotebookDao innen = mock(NotebookDao.class);
        when(innen.findeNachInventarnr("NB-200")).thenReturn(nb);     // Stub-Verhalten
        SchreibgeschuetzterNotebookDao dao = new SchreibgeschuetzterNotebookDao(innen);

        assertSame(nb, dao.findeNachInventarnr("NB-200"));

        verify(innen).findeNachInventarnr("NB-200");                  // Mock-Pruefung
        verifyNoMoreInteractions(innen);
    }
}
