package de.musterschule.assethub.factory;

import static de.musterschule.assethub.factory.Feldart.DATUM;
import static de.musterschule.assethub.factory.Feldart.TEXT;
import static de.musterschule.assethub.factory.Feldart.WAHRHEITSWERT;
import static de.musterschule.assethub.factory.Feldart.ZAHL;

import java.util.ArrayList;
import java.util.List;

/**
 * Alle Geraetetypen, die die AssetFactory erzeugen kann.
 *
 * Woche 7: Jeder Typ kennt jetzt seine Felder (Name und Datentyp) in
 * der Reihenfolge des Zeilenformats. CSV, XML und JSON verwenden alle
 * DIESE Liste - das Format steht damit an genau einer Stelle.
 */
public enum AssetTyp {

    NOTEBOOK(new Feld("ramGb", ZAHL), new Feld("seriennummer", TEXT),
             new Feld("letzteWartung", DATUM)),
    MONITOR(new Feld("zoll", ZAHL)),
    DRUCKER(new Feld("tonerTyp", TEXT), new Feld("farbdruck", WAHRHEITSWERT),
            new Feld("letzteWartung", DATUM)),
    SERVER(new Feld("heHoehe", ZAHL), new Feld("cpus", ZAHL),
           new Feld("letzteWartung", DATUM));

    /** Felder, die jedes Asset hat (Basisklasse Asset). */
    private static final List<Feld> GEMEINSAM = List.of(
            new Feld("inventarnr", TEXT), new Feld("bezeichnung", TEXT),
            new Feld("kaufdatum", DATUM), new Feld("kaufpreis", ZAHL));

    private final List<Feld> eigene;

    AssetTyp(Feld... eigene) {
        this.eigene = List.of(eigene);
    }

    /** Alle Felder dieses Typs: erst die gemeinsamen, dann die eigenen. */
    public List<Feld> felder() {
        List<Feld> alle = new ArrayList<>(GEMEINSAM);
        alle.addAll(eigene);
        return List.copyOf(alle);
    }
}
