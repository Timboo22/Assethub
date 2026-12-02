package de.musterschule.assethub.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.model.Ausleihbar;
import de.musterschule.assethub.model.Wartbar;

/**
 * Statusbericht fuer die IT-Leitung: faellige Wartungen und
 * ueberfaellige Ausleihen mit Mahngebuehr (Woche 8).
 */
public class Statusbericht {

    /** Mahngebuehr je Tag Verspaetung. */
    static final BigDecimal GEBUEHR_JE_TAG = new BigDecimal("0.30");

    /** Hoechstens so viel Mahngebuehr je Geraet. */
    static final BigDecimal HOECHSTGEBUEHR = new BigDecimal("15.00");

    private final List<Asset> bestand;

    /** @param bestand alle Geraete, die der Bericht beruecksichtigt */
    public Statusbericht(List<Asset> bestand) {
        this.bestand = List.copyOf(bestand);
    }

    /**
     * @param stichtag    Tag, auf den sich der Bericht bezieht
     * @param vorlaufTage Wartungen, die bis stichtag + vorlaufTage faellig
     *                    werden, erscheinen im Bericht (Grenztag eingeschlossen)
     * @return Berichtszeilen, fertig zur Ausgabe
     */
    public List<String> erstellen(LocalDate stichtag, int vorlaufTage) {
        List<String> zeilen = new ArrayList<>();
        zeilen.add("STATUSBERICHT zum " + stichtag);
        zeilen.add("");
        wartungenAnhaengen(zeilen, stichtag, vorlaufTage);
        zeilen.add("");
        BigDecimal summe = ausleihenAnhaengen(zeilen, stichtag);
        zeilen.add("");
        zeilen.add("Summe Gebuehren: " + Asset.euro(summe) + " EUR");
        return zeilen;
    }

    private void wartungenAnhaengen(List<String> zeilen, LocalDate stichtag, int vorlaufTage) {
        zeilen.add("Faellige Wartungen (Vorlauf " + vorlaufTage + " Tage):");
        LocalDate grenze = stichtag.plusDays(vorlaufTage);
        int anzahlWartungen = 0;
        for (Asset a : bestand) {
            if (!(a instanceof Wartbar w)) {
                continue;                   // z.B. Monitor: wird nicht gewartet
            }
            LocalDate faellig = w.naechsteWartung();
            if (faellig.isAfter(grenze)) {
                continue;                   // faellig erst nach dem Vorlauf
            }
            zeilen.add("  " + geraetText(a) + ": " + wartungsText(stichtag, faellig));
            anzahlWartungen++;
        }
        keineFallsLeer(zeilen, anzahlWartungen);
    }

    /** Haengt die ueberfaelligen Ausleihen an und liefert die Summe der Gebuehren. */
    private BigDecimal ausleihenAnhaengen(List<String> zeilen, LocalDate stichtag) {
        zeilen.add("Ueberfaellige Ausleihen:");
        BigDecimal summe = BigDecimal.ZERO;
        int anzahlAusleihen = 0;
        for (Asset a : bestand) {
            // nicht ausleihbar, nicht verliehen oder noch in der Frist: weiter
            if (!(a instanceof Ausleihbar ausleihbar) || !ausleihbar.istUeberfaellig(stichtag)) {
                continue;
            }
            long tage = ChronoUnit.DAYS.between(ausleihbar.rueckgabeDatum().orElseThrow(), stichtag);
            BigDecimal gebuehr = gebuehrFuer(tage);
            summe = summe.add(gebuehr);
            String nutzer = ausleihbar.aktuellerNutzer().orElseThrow().getName();
            zeilen.add("  " + geraetText(a) + " bei " + nutzer + ": " + tage
                    + " Tage, Gebuehr " + Asset.euro(gebuehr) + " EUR");
            anzahlAusleihen++;
        }
        keineFallsLeer(zeilen, anzahlAusleihen);
        return summe;
    }

    /** Mahngebuehr fuer so viele Tage Verspaetung, hoechstens HOECHSTGEBUEHR. */
    static BigDecimal gebuehrFuer(long tage) {
        return GEBUEHR_JE_TAG.multiply(BigDecimal.valueOf(tage)).min(HOECHSTGEBUEHR);
    }

    private static String wartungsText(LocalDate stichtag, LocalDate faellig) {
        long tage = ChronoUnit.DAYS.between(stichtag, faellig);
        if (tage < 0) {
            return "seit " + (-tage) + " Tagen ueberfaellig";
        }
        return "in " + tage + " Tagen";
    }

    private static String geraetText(Asset a) {
        return a.getInventarnr() + " " + a.getBezeichnung();
    }

    private static void keineFallsLeer(List<String> zeilen, int anzahl) {
        if (anzahl == 0) {
            zeilen.add("  keine");
        }
    }
}
