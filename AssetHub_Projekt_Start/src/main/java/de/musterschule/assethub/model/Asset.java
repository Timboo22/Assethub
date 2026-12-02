package de.musterschule.assethub.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

/**
 * Gemeinsame Basisklasse aller Geraetetypen (Woche 1 und 2).
 */
public abstract class Asset implements Comparable<Asset>, Exportierbar {

    public static final LocalDate STICHTAG = LocalDate.of(2026, 9, 1);

    private final String inventarnr;
    private final String bezeichnung;
    private final LocalDate kaufdatum;
    private final BigDecimal kaufpreis;

    protected Asset(String inventarnr, String bezeichnung,
                     LocalDate kaufdatum, BigDecimal kaufpreis) {
        this.inventarnr = inventarnr;
        this.bezeichnung = bezeichnung;
        this.kaufdatum = kaufdatum;
        this.kaufpreis = kaufpreis;
    }

    public abstract int nutzungsdauerInJahren();

    public abstract String getInventarzeile();

    public String getInventarnr() {
        return inventarnr;
    }

    public String getBezeichnung() {
        return bezeichnung;
    }

    public LocalDate getKaufdatum() {
        return kaufdatum;
    }

    public BigDecimal getKaufpreis() {
        return kaufpreis;
    }

    public BigDecimal berechneRestwert() {
        long monateGesamt = nutzungsdauerInJahren() * 12L;
        // Woche 6: Ein Grenzwerttest hat gezeigt, dass ein Kaufdatum NACH dem
        // Stichtag einen Restwert UEBER dem Kaufpreis ergab (negatives Alter).
        // Fachlich geklaert: noch nicht abgeschrieben -> voller Kaufpreis.
        long monateAlt = Math.max(0, ChronoUnit.MONTHS.between(kaufdatum, STICHTAG));
        if (monateAlt >= monateGesamt) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return kaufpreis
                .multiply(BigDecimal.valueOf(monateGesamt - monateAlt))
                .divide(BigDecimal.valueOf(monateGesamt), 2, RoundingMode.HALF_UP);
    }

    @Override
    public String csvKopfzeile() {
        return String.join(TRENNZEICHEN,
                "inventarnr", "bezeichnung", "kaufdatum", "kaufpreis", "restwert");
    }

    @Override
    public String csvDatenzeile() {
        return String.join(TRENNZEICHEN,
                inventarnr,
                bezeichnung,
                kaufdatum.toString(),
                kaufpreis.toPlainString(),
                berechneRestwert().toPlainString());
    }

    @Override
    public int compareTo(Asset andere) {
        return this.inventarnr.compareTo(andere.inventarnr);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Asset other)) {
            return false;
        }
        return inventarnr.equals(other.inventarnr);
    }

    @Override
    public int hashCode() {
        return inventarnr.hashCode();
    }

    @Override
    public String toString() {
        return "%s (%s)".formatted(bezeichnung, inventarnr);
    }

    public static String euro(BigDecimal betrag) {
        NumberFormat f = NumberFormat.getNumberInstance(Locale.GERMANY);
        f.setMinimumFractionDigits(2);
        f.setMaximumFractionDigits(2);
        return f.format(betrag);
    }
}
