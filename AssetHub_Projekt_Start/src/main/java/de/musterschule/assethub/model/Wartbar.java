package de.musterschule.assethub.model;

import java.time.LocalDate;

/**
 * Vertrag fuer Geraete, die regelmaessig gewartet werden muessen.
 */
public interface Wartbar {

    int wartungsintervallInMonaten();

    LocalDate letzteWartung();

    default LocalDate naechsteWartung() {
        return letzteWartung().plusMonths(wartungsintervallInMonaten());
    }

    default boolean wartungFaellig(LocalDate stichtag) {
        return !naechsteWartung().isAfter(stichtag);
    }
}
