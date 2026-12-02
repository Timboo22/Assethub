package de.musterschule.assethub.dao.dekorierer;

import de.musterschule.assethub.dao.NotebookDao;
import de.musterschule.assethub.model.Notebook;

/**
 * Dekorierer, der das Verhalten nicht ergaenzt, sondern EINSCHRAENKT:
 * Lesen wird durchgereicht, Schreiben verweigert (z.B. fuer einen
 * Gastzugang oder eine Auswertung). Musterloesung Arbeitsblatt 3.
 */
public class SchreibgeschuetzterNotebookDao extends NotebookDaoDekorierer {

    public SchreibgeschuetzterNotebookDao(NotebookDao innen) {
        super(innen);
    }

    @Override
    public void speichern(Notebook notebook) {
        throw new UnsupportedOperationException(
                "Schreibgeschuetzt: speichern(" + notebook.getInventarnr() + ") nicht erlaubt");
    }

    @Override
    public void loeschen(String inventarnr) {
        throw new UnsupportedOperationException(
                "Schreibgeschuetzt: loeschen(" + inventarnr + ") nicht erlaubt");
    }
}
