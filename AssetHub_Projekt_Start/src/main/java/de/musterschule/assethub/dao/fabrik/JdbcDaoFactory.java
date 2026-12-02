package de.musterschule.assethub.dao.fabrik;

import de.musterschule.assethub.dao.DruckerDao;
import de.musterschule.assethub.dao.JdbcDruckerDao;
import de.musterschule.assethub.dao.JdbcMonitorDao;
import de.musterschule.assethub.dao.JdbcNotebookDao;
import de.musterschule.assethub.dao.MonitorDao;
import de.musterschule.assethub.dao.NotebookDao;

/**
 * Konkrete Fabrik 1: alle DAOs sprechen per JDBC mit MySQL.
 */
public class JdbcDaoFactory implements DaoFactory {

    private final String url;
    private final String benutzer;
    private final String passwort;

    public JdbcDaoFactory(String url, String benutzer, String passwort) {
        this.url = url;
        this.benutzer = benutzer;
        this.passwort = passwort;
    }

    @Override
    public NotebookDao notebookDao() {
        return new JdbcNotebookDao(url, benutzer, passwort);
    }

    @Override
    public MonitorDao monitorDao() {
        return new JdbcMonitorDao(url, benutzer, passwort);
    }

    @Override
    public DruckerDao druckerDao() {
        return new JdbcDruckerDao(url, benutzer, passwort);
    }
}
