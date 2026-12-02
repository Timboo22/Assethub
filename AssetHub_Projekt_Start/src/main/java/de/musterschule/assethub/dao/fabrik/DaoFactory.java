package de.musterschule.assethub.dao.fabrik;

import de.musterschule.assethub.config.DatenbankKonfiguration;
import de.musterschule.assethub.dao.DruckerDao;
import de.musterschule.assethub.dao.MonitorDao;
import de.musterschule.assethub.dao.NotebookDao;

/**
 * Abstract Factory: erzeugt eine ganze FAMILIE zusammengehoeriger
 * DAO-Objekte. Alle DAOs einer Fabrik arbeiten mit derselben Technik
 * (alle JDBC oder alle im Arbeitsspeicher) - eine Mischung ist
 * dadurch ausgeschlossen.
 */
public interface DaoFactory {

    NotebookDao notebookDao();

    MonitorDao monitorDao();

    DruckerDao druckerDao();

    /**
     * Waehlt die passende Fabrik anhand der Konfiguration (Singleton).
     * Einzige Stelle im Programm, an der "jdbc" oder "inmemory"
     * ausgewertet wird.
     */
    static DaoFactory ausKonfiguration() {
        DatenbankKonfiguration k = DatenbankKonfiguration.getInstanz();
        return switch (k.getSpeicherart()) {
            case "jdbc" -> new JdbcDaoFactory(k.getUrl(), k.getBenutzer(), k.getPasswort());
            case "inmemory" -> new InMemoryDaoFactory();
            default -> throw new IllegalStateException(
                    "Unbekannte Speicherart in db.properties: " + k.getSpeicherart());
        };
    }
}
