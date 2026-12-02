package de.musterschule.assethub.dao;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.model.Drucker;

/**
 * DruckerDao im Arbeitsspeicher (Musterloesung Arbeitsblatt 2).
 */
public class InMemoryDruckerDao implements DruckerDao {

    private final Map<String, Drucker> speicher = new TreeMap<>();

    @Override
    public void speichern(Drucker drucker) {
        speicher.put(drucker.getInventarnr(), drucker);
    }

    @Override
    public Drucker findeNachInventarnr(String inventarnr) throws AssetNotFoundException {
        Drucker d = speicher.get(inventarnr);
        if (d == null) {
            throw new AssetNotFoundException(inventarnr);
        }
        return d;
    }

    @Override
    public List<Drucker> findeAlle() {
        return new ArrayList<>(speicher.values());
    }

    @Override
    public void loeschen(String inventarnr) throws AssetNotFoundException {
        if (speicher.remove(inventarnr) == null) {
            throw new AssetNotFoundException(inventarnr);
        }
    }
}
