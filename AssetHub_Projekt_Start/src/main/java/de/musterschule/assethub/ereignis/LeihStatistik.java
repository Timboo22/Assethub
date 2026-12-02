package de.musterschule.assethub.ereignis;

import java.util.Map;
import java.util.TreeMap;

/**
 * Konkreter Beobachter 2 (Musterloesung Arbeitsblatt 5): zaehlt pro
 * Mitarbeiter/in, wie oft ausgeliehen wurde.
 */
public class LeihStatistik implements AusleihBeobachter {

    private final Map<String, Integer> ausleihenJeName = new TreeMap<>();

    @Override
    public void ereignisEingetreten(AusleihEreignis e) {
        if (e.typ() == EreignisTyp.AUSGELIEHEN) {
            ausleihenJeName.merge(e.mitarbeiter().getName(), 1, Integer::sum);
        }
    }

    public Map<String, Integer> getAusleihenJeName() {
        return Map.copyOf(ausleihenJeName);
    }

    public String bericht() {
        StringBuilder sb = new StringBuilder();
        ausleihenJeName.forEach((name, anzahl) ->
                sb.append("  ").append(name).append(": ").append(anzahl).append('\n'));
        return sb.toString();
    }
}
