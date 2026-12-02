package de.musterschule.assethub.dao.dekorierer;

import java.util.List;

import de.musterschule.assethub.dao.NotebookDao;
import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.model.Notebook;

/**
 * Decorator-Basisklasse: IST ein NotebookDao (implements) und HAT ein
 * NotebookDao (Attribut "innen"). Jede Methode reicht den Aufruf
 * unveraendert nach innen weiter. Konkrete Dekorierer ueberschreiben
 * nur die Methoden, die sie ergaenzen wollen.
 */
public abstract class NotebookDaoDekorierer implements NotebookDao {

    protected final NotebookDao innen;

    protected NotebookDaoDekorierer(NotebookDao innen) {
        this.innen = innen;
    }

    @Override
    public void speichern(Notebook notebook) {
        innen.speichern(notebook);
    }

    @Override
    public Notebook findeNachInventarnr(String inventarnr) throws AssetNotFoundException {
        return innen.findeNachInventarnr(inventarnr);
    }

    @Override
    public List<Notebook> findeAlle() {
        return innen.findeAlle();
    }

    @Override
    public void loeschen(String inventarnr) throws AssetNotFoundException {
        innen.loeschen(inventarnr);
    }
}
