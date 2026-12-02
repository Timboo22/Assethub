package de.musterschule.assethub.dao.dekorierer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.testdoppel.NotebookDaoSpy;

/**
 * Musterloesung Zusatzaufgabe Z1: Der Protokoll-Dekorierer reicht eine
 * Exception des inneren DAOs unveraendert weiter und zaehlt trotzdem.
 */
class ZusatzZ1Test {

    @Test
    void exceptionWirdUnveraendertWeitergereichtUndGezaehlt() {
        NotebookDaoSpy innen = new NotebookDaoSpy();   // leer
        ProtokollierenderNotebookDao dao = new ProtokollierenderNotebookDao(innen);

        AssetNotFoundException e = assertThrows(AssetNotFoundException.class,
                () -> dao.findeNachInventarnr("NB-404"));

        assertEquals("NB-404", e.getInventarnr());
        assertEquals(1, dao.getAufrufe());
        assertEquals(List.of("findeNachInventarnr(NB-404)"), innen.getAufrufe());
    }
}
