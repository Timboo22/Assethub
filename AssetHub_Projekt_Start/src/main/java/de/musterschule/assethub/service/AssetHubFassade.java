package de.musterschule.assethub.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import de.musterschule.assethub.config.DatenbankKonfiguration;
import de.musterschule.assethub.dao.AssetDao;
import de.musterschule.assethub.dao.DruckerDao;
import de.musterschule.assethub.dao.MonitorDao;
import de.musterschule.assethub.dao.NotebookDao;
import de.musterschule.assethub.dao.dekorierer.ProtokollierenderNotebookDao;
import de.musterschule.assethub.dao.fabrik.DaoFactory;
import de.musterschule.assethub.ereignis.AusleihBeobachter;
import de.musterschule.assethub.ereignis.AusleihEreignis;
import de.musterschule.assethub.ereignis.EreignisTyp;
import de.musterschule.assethub.ereignis.EreignisVerteiler;
import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.model.Ausleihbar;
import de.musterschule.assethub.model.Drucker;
import de.musterschule.assethub.model.Mitarbeiter;
import de.musterschule.assethub.model.Monitor;
import de.musterschule.assethub.model.Notebook;

/**
 * Facade (Fassade): EIN einfacher Einstiegspunkt fuer alle
 * Anwendungsfaelle von AssetHub. Wer AssetHub benutzt - heute die
 * Konsolen-Demo, ab Woche 7 auch CSV-Import und REST-Schnittstelle -
 * ruft nur diese Klasse auf und muss weder DAOs noch Fabriken noch
 * Ereignisse kennen.
 */
public class AssetHubFassade {

    private final NotebookDao notebookDao;
    private final MonitorDao monitorDao;
    private final DruckerDao druckerDao;

    /** Woche 8 (Z 1): alle DAOs, in der Reihenfolge, in der gesucht wird. */
    private final List<AssetDao<? extends Asset>> alleDaos;

    private final EreignisVerteiler ereignisse = new EreignisVerteiler();

    /**
     * Laufende Ausleihen (Inventarnummer -> Geraeteobjekt). Noetig, weil
     * das Schema den Ausleihstatus (noch) nicht speichert: ein JDBC-DAO
     * liefert bei jedem Lesen ein NEUES Objekt ohne Ausleihstatus. Die
     * Fassade merkt sich deshalb das verliehene Objekt selbst.
     */
    private final Map<String, Asset> verliehen = new HashMap<>();

    /** Konstruktor fuer Tests: DAOs werden direkt uebergeben. */
    public AssetHubFassade(NotebookDao notebookDao, MonitorDao monitorDao,
                           DruckerDao druckerDao) {
        this.notebookDao = notebookDao;
        this.monitorDao = monitorDao;
        this.druckerDao = druckerDao;
        this.alleDaos = List.of(notebookDao, monitorDao, druckerDao);
    }

    /** Konstruktor fuer den Betrieb: eine DAO-Familie wird uebergeben. */
    public AssetHubFassade(DaoFactory fabrik) {
        this(fabrik.notebookDao(), fabrik.monitorDao(), fabrik.druckerDao());
    }

    /**
     * Baut die Fassade so zusammen, wie db.properties es vorgibt.
     * Einzige Stelle, an der der Singleton abgefragt wird.
     */
    public static AssetHubFassade ausKonfiguration() {
        DaoFactory fabrik = DaoFactory.ausKonfiguration();
        if (DatenbankKonfiguration.getInstanz().isProtokollAktiv()) {
            NotebookDao mitProtokoll = new ProtokollierenderNotebookDao(fabrik.notebookDao());
            return new AssetHubFassade(mitProtokoll, fabrik.monitorDao(), fabrik.druckerDao());
        }
        return new AssetHubFassade(fabrik);
    }

    // ---------------------------------------------------------------
    // Beobachter
    // ---------------------------------------------------------------
    public void beobachterAnmelden(AusleihBeobachter b) {
        ereignisse.anmelden(b);
    }

    public void beobachterAbmelden(AusleihBeobachter b) {
        ereignisse.abmelden(b);
    }

    // ---------------------------------------------------------------
    // Geraete erfassen (Factory + DAO)
    // ---------------------------------------------------------------
    public Asset erfassen(String zeile) {
        return erfassen(AssetFactory.ausZeile(zeile));
    }

    /**
     * Woche 7: erfasst ein bereits erzeugtes Asset (z.B. aus JSON).
     * Eine vorhandene Inventarnummer wird ueberschrieben (DAO-Vertrag
     * aus Woche 4) - wer das verhindern will, prueft vorher mit
     * findeAsset (siehe REST-Schnittstelle: 409 Conflict).
     */
    public Asset erfassen(Asset neu) {
        if (neu instanceof Notebook n) {
            notebookDao.speichern(n);
        } else if (neu instanceof Monitor m) {
            monitorDao.speichern(m);
        } else if (neu instanceof Drucker d) {
            druckerDao.speichern(d);
        } else {
            throw new UnsupportedOperationException(
                    "Fuer " + neu.getClass().getSimpleName() + " gibt es noch kein DAO");
        }
        return neu;
    }

    // ---------------------------------------------------------------
    // Ausleihen und Zurueckgeben (DAO + Observer)
    // ---------------------------------------------------------------
    public void notebookAusleihen(String inventarnr, Mitarbeiter m, int tage)
            throws AssetNotFoundException {
        verleihen(notebookDao.findeNachInventarnr(inventarnr), m, tage);
    }

    public void notebookZurueckgeben(String inventarnr) throws AssetNotFoundException {
        zuruecknehmen(notebookDao.findeNachInventarnr(inventarnr));
    }

    public void monitorAusleihen(String inventarnr, Mitarbeiter m, int tage)
            throws AssetNotFoundException {
        verleihen(monitorDao.findeNachInventarnr(inventarnr), m, tage);
    }

    public void monitorZurueckgeben(String inventarnr) throws AssetNotFoundException {
        zuruecknehmen(monitorDao.findeNachInventarnr(inventarnr));
    }

    /**
     * Woche 7, Musterloesung Arbeitsblatt 4: Ausleihe ueber die
     * Inventarnummer, egal ob Notebook oder Monitor (fuer REST).
     */
    public void ausleihen(String inventarnr, Mitarbeiter m, int tage)
            throws AssetNotFoundException {
        verleihen(findeAsset(inventarnr), m, tage);
    }

    /** Woche 7, Musterloesung Arbeitsblatt 4: Rueckgabe ueber die Inventarnummer. */
    public void zurueckgeben(String inventarnr) throws AssetNotFoundException {
        zuruecknehmen(findeAsset(inventarnr));
    }

    /**
     * Woche 7, Musterloesung Arbeitsblatt 3: loescht ein Geraet. Ein
     * verliehenes Geraet darf nicht geloescht werden.
     */
    public void loeschen(String inventarnr) throws AssetNotFoundException {
        Asset a = findeAsset(inventarnr);
        if (verliehen.containsKey(inventarnr)) {
            throw new IllegalStateException(a + " ist verliehen und kann nicht geloescht werden");
        }
        for (AssetDao<? extends Asset> dao : alleDaos) {
            try {
                dao.loeschen(inventarnr);
                return;
            } catch (AssetNotFoundException nichtInDiesemDao) {
                // im naechsten DAO weiter
            }
        }
    }

    private Asset aktuellerStand(Asset ausDao) {
        return verliehen.getOrDefault(ausDao.getInventarnr(), ausDao);
    }

    private void verleihen(Asset ausDao, Mitarbeiter m, int tage) {
        Asset geraet = aktuellerStand(ausDao);
        if (!(geraet instanceof Ausleihbar a)) {
            throw new IllegalArgumentException(geraet + " ist nicht ausleihbar");
        }
        a.ausleihenAn(m, tage);
        verliehen.put(geraet.getInventarnr(), geraet);
        ereignisse.melden(new AusleihEreignis(
                EreignisTyp.AUSGELIEHEN, geraet, m, Asset.STICHTAG));
    }

    private void zuruecknehmen(Asset ausDao) {
        Asset geraet = aktuellerStand(ausDao);
        if (!(geraet instanceof Ausleihbar a)) {
            throw new IllegalArgumentException(geraet + " ist nicht ausleihbar");
        }
        Mitarbeiter bisher = a.aktuellerNutzer().orElseThrow(() ->
                new IllegalStateException(geraet + " ist gar nicht verliehen"));
        a.zurueckgeben();
        verliehen.remove(geraet.getInventarnr());
        ereignisse.melden(new AusleihEreignis(
                EreignisTyp.ZURUECKGEGEBEN, geraet, bisher, Asset.STICHTAG));
    }

    // ---------------------------------------------------------------
    // Abfragen
    // ---------------------------------------------------------------
    public List<Notebook> alleNotebooks() {
        return notebookDao.findeAlle();
    }

    /**
     * Woche 7: alle Geraete aller DAOs, sortiert nach Inventarnummer -
     * Grundlage fuer CSV-Export und GET /api/assets.
     */
    public List<Asset> alleAssets() {
        List<Asset> alle = new ArrayList<>();
        for (AssetDao<? extends Asset> dao : alleDaos) {
            for (Asset a : dao.findeAlle()) {
                alle.add(aktuellerStand(a));
            }
        }
        alle.sort(null);
        return alle;
    }

    /**
     * Woche 7: sucht eine Inventarnummer in allen DAOs - fuer
     * GET /api/assets/{inventarnr}.
     */
    public Asset findeAsset(String inventarnr) throws AssetNotFoundException {
        for (AssetDao<? extends Asset> dao : alleDaos) {
            try {
                return aktuellerStand(dao.findeNachInventarnr(inventarnr));
            } catch (AssetNotFoundException nichtInDiesemDao) {
                // im naechsten DAO weiter
            }
        }
        throw new AssetNotFoundException(inventarnr);
    }

    /**
     * Inventarbericht ueber alle Notebooks und Monitore, sortiert nach
     * Inventarnummer, mit Summe der Restwerte in der letzten Zeile.
     */
    public List<String> inventarbericht() {
        List<Asset> alle = new ArrayList<>();
        alle.addAll(notebookDao.findeAlle());
        alle.addAll(monitorDao.findeAlle());
        alle.sort(null); // Asset implementiert Comparable (Inventarnummer)

        List<String> zeilen = new ArrayList<>();
        BigDecimal summe = BigDecimal.ZERO;
        for (Asset a : alle) {
            zeilen.add(a.getInventarzeile());
            summe = summe.add(a.berechneRestwert());
        }
        zeilen.add("Summe Restwerte: " + Asset.euro(summe) + " EUR");
        return zeilen;
    }
}
