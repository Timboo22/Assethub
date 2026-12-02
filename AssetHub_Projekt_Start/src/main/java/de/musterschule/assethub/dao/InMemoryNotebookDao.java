package de.musterschule.assethub.dao;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.model.Notebook;

/**
 * NotebookDao ohne Datenbank: haelt die Objekte in einer Map im
 * Arbeitsspeicher. Gleicher Vertrag wie JdbcNotebookDao - wer gegen
 * das Interface programmiert, merkt keinen Unterschied (ausser dass
 * nach Programmende alles weg ist). Ideal fuer Tests (Woche 6).
 */
public class InMemoryNotebookDao implements NotebookDao {

    // TreeMap: Schluessel sortiert -> findeAlle() liefert wie
    // "ORDER BY inventarnr" im JDBC-DAO
    private final Map<String, Notebook> speicher = new TreeMap<>();

    @Override
    public void speichern(Notebook notebook) {
        speicher.put(notebook.getInventarnr(), notebook);
    }

    @Override
    public Notebook findeNachInventarnr(String inventarnr) throws AssetNotFoundException {
        Notebook n = speicher.get(inventarnr);
        if (n == null) {
            throw new AssetNotFoundException(inventarnr);
        }
        return n;
    }

    @Override
    public List<Notebook> findeAlle() {
        return new ArrayList<>(speicher.values());
    }

    @Override
    public void loeschen(String inventarnr) throws AssetNotFoundException {
        if (speicher.remove(inventarnr) == null) {
            throw new AssetNotFoundException(inventarnr);
        }
    }
}
