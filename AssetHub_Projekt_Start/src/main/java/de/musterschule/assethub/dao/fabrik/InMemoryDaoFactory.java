package de.musterschule.assethub.dao.fabrik;

import de.musterschule.assethub.dao.DruckerDao;
import de.musterschule.assethub.dao.InMemoryDruckerDao;
import de.musterschule.assethub.dao.InMemoryMonitorDao;
import de.musterschule.assethub.dao.InMemoryNotebookDao;
import de.musterschule.assethub.dao.MonitorDao;
import de.musterschule.assethub.dao.NotebookDao;

/**
 * Konkrete Fabrik 2: alle DAOs arbeiten im Arbeitsspeicher, ohne
 * Datenbank. Die Fabrik liefert pro DAO-Art immer dasselbe Objekt,
 * damit gespeicherte Daten beim naechsten Aufruf noch da sind.
 */
public class InMemoryDaoFactory implements DaoFactory {

    private final NotebookDao notebookDao = new InMemoryNotebookDao();
    private final MonitorDao monitorDao = new InMemoryMonitorDao();
    private final DruckerDao druckerDao = new InMemoryDruckerDao();

    @Override
    public NotebookDao notebookDao() {
        return notebookDao;
    }

    @Override
    public MonitorDao monitorDao() {
        return monitorDao;
    }

    @Override
    public DruckerDao druckerDao() {
        return druckerDao;
    }
}
