package de.musterschule.assethub.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Server sind bewusst NICHT ausleihbar - genau das kann eine reine
 * Vererbungshierarchie nicht ausdruecken (siehe Woche 3).
 */
public class Server extends Asset implements Wartbar {

    private final int heHoehe;
    private final int cpus;
    private LocalDate letzteWartung;

    public Server(String inventarnr, String bezeichnung, LocalDate kaufdatum,
                   BigDecimal kaufpreis, int heHoehe, int cpus,
                   LocalDate letzteWartung) {
        super(inventarnr, bezeichnung, kaufdatum, kaufpreis);
        this.heHoehe = heHoehe;
        this.cpus = cpus;
        this.letzteWartung = letzteWartung;
    }

    public int getHeHoehe() {
        return heHoehe;
    }

    public int getCpus() {
        return cpus;
    }

    @Override
    public int nutzungsdauerInJahren() {
        return 7;
    }

    @Override
    public String getInventarzeile() {
        return "Server %s, %dHE, %d CPUs, Restwert %s EUR".formatted(
                getInventarnr(), heHoehe, cpus, euro(berechneRestwert()));
    }

    @Override
    public int wartungsintervallInMonaten() {
        return 3;
    }

    @Override
    public LocalDate letzteWartung() {
        return letzteWartung;
    }

    public void setLetzteWartung(LocalDate letzteWartung) {
        this.letzteWartung = letzteWartung;
    }
}
