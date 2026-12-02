package de.musterschule.assethub.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Drucker extends Asset implements Wartbar {

    private final String tonerTyp;
    private final boolean farbdruck;
    private LocalDate letzteWartung;

    public Drucker(String inventarnr, String bezeichnung, LocalDate kaufdatum,
                    BigDecimal kaufpreis, String tonerTyp, boolean farbdruck,
                    LocalDate letzteWartung) {
        super(inventarnr, bezeichnung, kaufdatum, kaufpreis);
        this.tonerTyp = tonerTyp;
        this.farbdruck = farbdruck;
        this.letzteWartung = letzteWartung;
    }

    public String getTonerTyp() {
        return tonerTyp;
    }

    public boolean isFarbdruck() {
        return farbdruck;
    }

    @Override
    public int nutzungsdauerInJahren() {
        return 5;
    }

    @Override
    public String getInventarzeile() {
        return "Drucker %s, Toner %s, Restwert %s EUR".formatted(
                getInventarnr(), tonerTyp, euro(berechneRestwert()));
    }

    @Override
    public int wartungsintervallInMonaten() {
        return 6;
    }

    @Override
    public LocalDate letzteWartung() {
        return letzteWartung;
    }

    public void setLetzteWartung(LocalDate letzteWartung) {
        this.letzteWartung = letzteWartung;
    }
}
