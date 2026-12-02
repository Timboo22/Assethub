package de.musterschule.assethub.model;

import java.time.LocalDate;
import java.util.Optional;

/**
 * Vertrag fuer Geraete, die an Mitarbeitende ausgeliehen werden koennen.
 */
public interface Ausleihbar {

    int MAX_LEIHDAUER_TAGE = 90;

    boolean istVerfuegbar();

    void ausleihenAn(Mitarbeiter m, int tage);

    void zurueckgeben();

    Optional<Mitarbeiter> aktuellerNutzer();

    Optional<LocalDate> rueckgabeDatum();

    default boolean istUeberfaellig(LocalDate stichtag) {
        return rueckgabeDatum()
                .map(datum -> datum.isBefore(stichtag))
                .orElse(false);
    }
}
