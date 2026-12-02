package de.musterschule.assethub.dao;

import java.util.List;

import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.exception.PersistenzException;
import de.musterschule.assethub.model.Asset;

/**
 * Woche 8, Zusatzaufgabe Z 1: gemeinsamer DAO-Vertrag fuer alle
 * Geraetearten. NotebookDao, MonitorDao und DruckerDao hatten bis
 * Woche 7 dieselben vier Methoden - nur mit anderem Typ. Der
 * Typparameter T haelt die Typsicherheit: ein {@code AssetDao<Monitor>}
 * nimmt nur Monitore an.
 *
 * @param <T> die Geraeteart, die dieses DAO speichert
 */
public interface AssetDao<T extends Asset> {

    void speichern(T asset) throws PersistenzException;

    T findeNachInventarnr(String inventarnr)
            throws AssetNotFoundException, PersistenzException;

    List<T> findeAlle() throws PersistenzException;

    void loeschen(String inventarnr)
            throws AssetNotFoundException, PersistenzException;
}
