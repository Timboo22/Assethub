package de.musterschule.assethub.dao.dekorierer;

import java.util.List;

import de.musterschule.assethub.dao.NotebookDao;
import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.model.Notebook;

/**
 * Konkreter Dekorierer: protokolliert jeden DAO-Aufruf mit laufender
 * Nummer, ohne dass JdbcNotebookDao oder InMemoryNotebookDao
 * geaendert werden muessen.
 */
public class ProtokollierenderNotebookDao extends NotebookDaoDekorierer {

    private int aufrufe;

    public ProtokollierenderNotebookDao(NotebookDao innen) {
        super(innen);
    }

    private void protokoll(String text) {
        aufrufe++;
        System.out.println("  [Protokoll #" + aufrufe + "] " + text);
    }

    @Override
    public void speichern(Notebook notebook) {
        protokoll("speichern(" + notebook.getInventarnr() + ")");
        super.speichern(notebook);
    }

    @Override
    public Notebook findeNachInventarnr(String inventarnr) throws AssetNotFoundException {
        protokoll("findeNachInventarnr(" + inventarnr + ")");
        return super.findeNachInventarnr(inventarnr);
    }

    @Override
    public List<Notebook> findeAlle() {
        List<Notebook> alle = super.findeAlle();
        protokoll("findeAlle() -> " + alle.size() + " Treffer");
        return alle;
    }

    @Override
    public void loeschen(String inventarnr) throws AssetNotFoundException {
        protokoll("loeschen(" + inventarnr + ")");
        super.loeschen(inventarnr);
    }

    public int getAufrufe() {
        return aufrufe;
    }
}
