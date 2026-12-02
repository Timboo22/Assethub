package de.musterschule.assethub.model;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Hilfsobjekt fuer den Ausleihzustand eines Geraets (Delegation statt
 * Vererbung, siehe Woche 3).
 */
public class Ausleihstatus {

    private Mitarbeiter nutzer;
    private LocalDate rueckgabe;

    public boolean istVerfuegbar() {
        return nutzer == null;
    }

    public void ausleihenAn(Mitarbeiter m, int tage, LocalDate ab) {
        // Woche 6, Arbeitsblatt 3: ohne diese Pruefung "gelang" eine Ausleihe
        // an null - das Geraet blieb aber verfuegbar (Fehler durch Test gefunden)
        if (m == null) {
            throw new IllegalArgumentException("Ausleihe ohne Mitarbeiter ist nicht erlaubt");
        }
        if (!istVerfuegbar()) {
            throw new IllegalStateException(
                    "Geraet ist bereits an " + nutzer.getName() + " verliehen");
        }
        if (tage <= 0 || tage > Ausleihbar.MAX_LEIHDAUER_TAGE) {
            throw new IllegalArgumentException(
                    "Leihdauer muss zwischen 1 und "
                    + Ausleihbar.MAX_LEIHDAUER_TAGE + " Tagen liegen");
        }
        this.nutzer = m;
        this.rueckgabe = ab.plusDays(tage);
    }

    public void zurueckgeben() {
        this.nutzer = null;
        this.rueckgabe = null;
    }

    public Optional<Mitarbeiter> aktuellerNutzer() {
        return Optional.ofNullable(nutzer);
    }

    public Optional<LocalDate> rueckgabeDatum() {
        return Optional.ofNullable(rueckgabe);
    }
}
