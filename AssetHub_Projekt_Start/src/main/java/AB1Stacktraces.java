import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.model.Notebook;
import de.musterschule.assethub.model.Wartbar;

/*
 * AB1Stacktraces.java - Arbeitsblatt 1 (LF 11a, Woche 8)
 *
 * Jeder Fall erzeugt absichtlich eine Exception. Stellen Sie FALL auf
 * 1, 2, 3 oder 4 und starten Sie die Datei mit Run File (Umschalt+F6).
 */
public class AB1Stacktraces {

    static final int FALL = 1;

    public static void main(String[] args) {
        switch (FALL) {
            case 1 -> einlesen(List.of(
                    "MONITOR;MO-310;Dell P2423;2024-02-01;199.00;24",
                    "MONITOR;MO-311;LG 27UL500;2024-02-01"));
            case 2 -> einlesen(List.of(
                    "DRUCKER;DR-410;HP M404;2024-05-02;289.00;CF259X;false;01.07.2026"));
            case 3 -> wartungenPruefen(List.of(new Notebook("NB-210", "Testgeraet",
                    LocalDate.of(2025, 1, 10), new BigDecimal("999.00"), 16, "SN-210", null)));
            case 4 -> System.out.println(AssetFactory.ausZeile("TABLET;TB-1;iPad;2025-01-01;499.00"));
            default -> System.out.println("FALL muss 1, 2, 3 oder 4 sein");
        }
    }

    static void einlesen(List<String> zeilen) {
        for (String zeile : zeilen) {
            Asset a = AssetFactory.ausZeile(zeile);
            System.out.println("gelesen: " + a);
        }
    }

    static void wartungenPruefen(List<Asset> bestand) {
        for (Asset a : bestand) {
            if (a instanceof Wartbar w) {
                System.out.println(a.getInventarnr() + " faellig am " + w.naechsteWartung());
            }
        }
    }
}
