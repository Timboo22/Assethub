package de.musterschule.assethub.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

public class Notebook extends Asset implements Ausleihbar, Wartbar {

    private final int ramGb;
    private final String seriennummer;
    private final Ausleihstatus status = new Ausleihstatus();
    private LocalDate letzteWartung;

    public Notebook(String inventarnr, String bezeichnung, LocalDate kaufdatum,
                     BigDecimal kaufpreis, int ramGb, String seriennummer,
                     LocalDate letzteWartung) {
        super(inventarnr, bezeichnung, kaufdatum, kaufpreis);
        this.ramGb = ramGb;
        this.seriennummer = seriennummer;
        this.letzteWartung = letzteWartung;
    }

    public int getRamGb() {
        return ramGb;
    }

    public String getSeriennummer() {
        return seriennummer;
    }

    @Override
    public int nutzungsdauerInJahren() {
        return 3;
    }

    @Override
    public String getInventarzeile() {
        return "Notebook %s, %d GB RAM, Restwert %s EUR".formatted(
                getInventarnr(), ramGb, euro(berechneRestwert()));
    }

    @Override
    public boolean istVerfuegbar() {
        return status.istVerfuegbar();
    }

    @Override
    public void ausleihenAn(Mitarbeiter m, int tage) {
        status.ausleihenAn(m, tage, Asset.STICHTAG);
    }

    @Override
    public void zurueckgeben() {
        status.zurueckgeben();
    }

    @Override
    public Optional<Mitarbeiter> aktuellerNutzer() {
        return status.aktuellerNutzer();
    }

    @Override
    public Optional<LocalDate> rueckgabeDatum() {
        return status.rueckgabeDatum();
    }

    @Override
    public int wartungsintervallInMonaten() {
        return 12;
    }

    @Override
    public LocalDate letzteWartung() {
        return letzteWartung;
    }

    public void setLetzteWartung(LocalDate letzteWartung) {
        this.letzteWartung = letzteWartung;
    }
}
