package de.musterschule.assethub.schnittstelle;

import java.util.ArrayList;
import java.util.List;

/**
 * Woche 7: Zerlegen und Zusammensetzen von CSV-Zeilen nach RFC 4180
 * (Trennzeichen ; wie im deutschen Excel).
 *
 * Regel: Enthaelt ein Feld ein Trennzeichen oder ein Anfuehrungszeichen,
 * wird es in "..." eingeschlossen; ein " im Feld wird verdoppelt ("").
 *
 *   Monitor 27" Buero   ->   "Monitor 27"" Buero"
 *   Dock; USB-C         ->   "Dock; USB-C"
 *
 * Einschraenkung: Zeilenumbrueche innerhalb eines Feldes werden NICHT
 * unterstuetzt, weil AssetHub CSV-Dateien zeilenweise liest.
 */
public final class CsvFormat {

    public static final char TRENNZEICHEN = ';';
    private static final char ANFUEHRUNG = '"';

    private CsvFormat() {
        // reine Hilfsklasse - keine Objekte
    }

    /** Schliesst ein Feld in Anfuehrungszeichen ein, wenn es noetig ist. */
    public static String maskieren(String feld) {
        if (feld.contains("\n") || feld.contains("\r")) {
            throw new IllegalArgumentException("Zeilenumbruch im Feld nicht erlaubt: " + feld);
        }
        if (feld.indexOf(TRENNZEICHEN) < 0 && feld.indexOf(ANFUEHRUNG) < 0) {
            return feld;
        }
        return ANFUEHRUNG + feld.replace("\"", "\"\"") + ANFUEHRUNG;
    }

    /** Setzt Felder zu einer CSV-Zeile zusammen (jedes Feld maskiert). */
    public static String verbinden(List<String> felder) {
        List<String> maskiert = new ArrayList<>();
        for (String f : felder) {
            maskiert.add(maskieren(f));
        }
        return String.join(String.valueOf(TRENNZEICHEN), maskiert);
    }

    /**
     * Zerlegt eine CSV-Zeile in ihre Felder. Ersetzt zeile.split(";"),
     * das ein Semikolon IN einem Feld nicht von einem Trennzeichen
     * unterscheiden kann.
     */
    public static List<String> zerlegen(String zeile) {
        List<String> felder = new ArrayList<>();
        StringBuilder feld = new StringBuilder();
        boolean inAnfuehrung = false;
        int i = 0;
        while (i < zeile.length()) {
            char c = zeile.charAt(i);
            if (inAnfuehrung) {
                if (c == ANFUEHRUNG && i + 1 < zeile.length() && zeile.charAt(i + 1) == ANFUEHRUNG) {
                    feld.append(ANFUEHRUNG);   // "" im Feld -> ein "
                    i++;
                } else if (c == ANFUEHRUNG) {
                    inAnfuehrung = false;      // Feld in "..." ist zu Ende
                } else {
                    feld.append(c);
                }
            } else if (c == ANFUEHRUNG && feld.toString().isBlank()) {
                inAnfuehrung = true;           // Feld beginnt mit "
                feld.setLength(0);
            } else if (c == TRENNZEICHEN) {
                felder.add(feld.toString());
                feld.setLength(0);
            } else {
                feld.append(c);
            }
            i++;
        }
        if (inAnfuehrung) {
            throw new IllegalArgumentException("Anfuehrungszeichen nicht geschlossen: " + zeile);
        }
        felder.add(feld.toString());
        return felder;
    }
}
