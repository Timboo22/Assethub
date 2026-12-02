package de.musterschule.assethub.schnittstelle;

import java.util.List;

import de.musterschule.assethub.model.Asset;

/**
 * Woche 7: Ergebnis eines Imports. Ein fehlerhafter Datensatz bricht
 * den Import NICHT ab - er wird mit Zeilennummer in "fehler" notiert,
 * alle gueltigen Datensaetze werden trotzdem uebernommen.
 */
public record ImportErgebnis(List<Asset> importiert, List<String> fehler) {

    public ImportErgebnis {
        importiert = List.copyOf(importiert);
        fehler = List.copyOf(fehler);
    }

    public boolean fehlerfrei() {
        return fehler.isEmpty();
    }

    public String zusammenfassung() {
        return importiert.size() + " importiert, " + fehler.size() + " Fehler";
    }
}
