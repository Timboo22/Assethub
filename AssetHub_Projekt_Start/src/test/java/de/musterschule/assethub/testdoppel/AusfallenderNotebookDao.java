package de.musterschule.assethub.testdoppel;

import java.sql.SQLException;
import java.util.List;

import de.musterschule.assethub.dao.NotebookDao;
import de.musterschule.assethub.exception.PersistenzException;
import de.musterschule.assethub.model.Notebook;

/**
 * Stub (Woche 6, Schritt D5): ein NotebookDao, das sich wie eine
 * ausgefallene Datenbank verhaelt. Jeder Aufruf wirft dieselbe
 * PersistenzException, die auch JdbcNotebookDao werfen wuerde.
 * Mit einer echten Datenbank liesse sich dieser Fall kaum
 * zuverlaessig herstellen - mit dem Stub in jedem Testlauf.
 */
public class AusfallenderNotebookDao implements NotebookDao {

    private static PersistenzException ausfall() {
        return new PersistenzException("Datenbank nicht erreichbar",
                new SQLException("Communications link failure"));
    }

    @Override
    public void speichern(Notebook notebook) {
        throw ausfall();
    }

    @Override
    public Notebook findeNachInventarnr(String inventarnr) {
        throw ausfall();
    }

    @Override
    public List<Notebook> findeAlle() {
        throw ausfall();
    }

    @Override
    public void loeschen(String inventarnr) {
        throw ausfall();
    }
}
