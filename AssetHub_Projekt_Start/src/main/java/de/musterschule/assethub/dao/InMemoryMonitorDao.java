package de.musterschule.assethub.dao;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.model.Monitor;

/**
 * MonitorDao im Arbeitsspeicher - gleicher Aufbau wie InMemoryNotebookDao.
 */
public class InMemoryMonitorDao implements MonitorDao {

    private final Map<String, Monitor> speicher = new TreeMap<>();

    @Override
    public void speichern(Monitor monitor) {
        speicher.put(monitor.getInventarnr(), monitor);
    }

    @Override
    public Monitor findeNachInventarnr(String inventarnr) throws AssetNotFoundException {
        Monitor m = speicher.get(inventarnr);
        if (m == null) {
            throw new AssetNotFoundException(inventarnr);
        }
        return m;
    }

    @Override
    public List<Monitor> findeAlle() {
        return new ArrayList<>(speicher.values());
    }

    @Override
    public void loeschen(String inventarnr) throws AssetNotFoundException {
        if (speicher.remove(inventarnr) == null) {
            throw new AssetNotFoundException(inventarnr);
        }
    }
}
