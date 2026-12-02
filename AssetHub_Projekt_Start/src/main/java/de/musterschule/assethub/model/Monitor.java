package de.musterschule.assethub.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

public class Monitor extends Asset implements Ausleihbar {

    private final BigDecimal zoll;
    private final Ausleihstatus status = new Ausleihstatus();

    public Monitor(String inventarnr, String bezeichnung, LocalDate kaufdatum,
                    BigDecimal kaufpreis, BigDecimal zoll) {
        super(inventarnr, bezeichnung, kaufdatum, kaufpreis);
        this.zoll = zoll;
    }

    public BigDecimal getZoll() {
        return zoll;
    }

    @Override
    public int nutzungsdauerInJahren() {
        return 5;
    }

    @Override
    public String getInventarzeile() {
        return "Monitor %s, %s Zoll, Restwert %s EUR".formatted(
                getInventarnr(), zoll.toPlainString(), euro(berechneRestwert()));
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
}
