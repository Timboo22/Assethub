package de.musterschule.assethub.testdoppel;

import java.util.ArrayList;
import java.util.List;

import de.musterschule.assethub.dao.NotebookDao;
import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.model.Notebook;

/**
 * Musterloesung Arbeitsblatt 4: Spy. Arbeitet wie ein einfaches
 * In-Memory-DAO und schreibt zusaetzlich jeden Aufruf in eine Liste.
 * Der Test fragt die Liste hinterher ab ("Wurde speichern aufgerufen?").
 */
public class NotebookDaoSpy implements NotebookDao {

    private final List<String> aufrufe = new ArrayList<>();
    private final List<Notebook> bestand = new ArrayList<>();

    @Override
    public void speichern(Notebook notebook) {
        aufrufe.add("speichern(" + notebook.getInventarnr() + ")");
        bestand.add(notebook);
    }

    @Override
    public Notebook findeNachInventarnr(String inventarnr) throws AssetNotFoundException {
        aufrufe.add("findeNachInventarnr(" + inventarnr + ")");
        for (Notebook n : bestand) {
            if (n.getInventarnr().equals(inventarnr)) {
                return n;
            }
        }
        throw new AssetNotFoundException(inventarnr);
    }

    @Override
    public List<Notebook> findeAlle() {
        aufrufe.add("findeAlle()");
        return List.copyOf(bestand);
    }

    @Override
    public void loeschen(String inventarnr) {
        aufrufe.add("loeschen(" + inventarnr + ")");
        bestand.removeIf(n -> n.getInventarnr().equals(inventarnr));
    }

    public List<String> getAufrufe() {
        return List.copyOf(aufrufe);
    }
}
