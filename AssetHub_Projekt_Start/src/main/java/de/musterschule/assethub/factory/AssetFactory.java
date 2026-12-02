package de.musterschule.assethub.factory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.model.Drucker;
import de.musterschule.assethub.model.Monitor;
import de.musterschule.assethub.model.Notebook;
import de.musterschule.assethub.model.Server;
import de.musterschule.assethub.schnittstelle.CsvFormat;

/**
 * Factory (Fabrikmethode): erzeugt aus einer Textzeile das passende
 * Asset-Objekt. Aufrufer arbeiten nur mit dem Typ Asset und muessen
 * keine Unterklasse kennen.
 *
 * Zeilenformat (Trennzeichen ;, Felder wie in AssetTyp.felder()):
 *   NOTEBOOK;inventarnr;bezeichnung;kaufdatum;kaufpreis;ramGb;seriennr;letzteWartung
 *   MONITOR;inventarnr;bezeichnung;kaufdatum;kaufpreis;zoll
 *   DRUCKER;inventarnr;bezeichnung;kaufdatum;kaufpreis;tonerTyp;farbdruck;letzteWartung
 *   SERVER;inventarnr;bezeichnung;kaufdatum;kaufpreis;heHoehe;cpus;letzteWartung
 *
 * Woche 7: Die Zeile wird mit CsvFormat.zerlegen statt split(";")
 * zerlegt, damit Felder in "..." auch ein ; enthalten duerfen. Neu ist
 * der umgekehrte Weg (zuZeile, werteVon) fuer den Export sowie
 * ausWerten fuer XML und JSON.
 */
public final class AssetFactory {

    private AssetFactory() {
        // reine Hilfsklasse - keine Objekte
    }

    public static Asset ausZeile(String zeile) {
        List<String> f = CsvFormat.zerlegen(zeile);
        AssetTyp typ = typAus(f.get(0));
        pruefeFeldanzahl(typ, f.size() - 1, "Felder", 1);
        return erzeugen(typ, f.subList(1, f.size()), "Zeile: " + zeile);
    }

    /**
     * Woche 7: erzeugt ein Asset aus den Werten in der Reihenfolge von
     * typ.felder() - fuer XML- und JSON-Import.
     */
    public static Asset ausWerten(AssetTyp typ, List<String> werte) {
        pruefeFeldanzahl(typ, werte.size(), "Werte", 0);
        return erzeugen(typ, werte, "Datensatz: " + typ + " " + werte);
    }

    /** Woche 7: Gegenstueck zu ausZeile - ergibt wieder eine gueltige Zeile. */
    public static String zuZeile(Asset a) {
        List<String> felder = new ArrayList<>();
        felder.add(typVon(a).name());
        felder.addAll(werteVon(a));
        return CsvFormat.verbinden(felder);
    }

    /** Woche 7: Werte eines Assets als Text, Reihenfolge wie typ.felder(). */
    public static List<String> werteVon(Asset a) {
        List<String> w = new ArrayList<>(List.of(
                a.getInventarnr(), a.getBezeichnung(),
                a.getKaufdatum().toString(), a.getKaufpreis().toPlainString()));
        if (a instanceof Notebook n) {
            w.addAll(List.of(String.valueOf(n.getRamGb()), n.getSeriennummer(),
                    n.letzteWartung().toString()));
        } else if (a instanceof Monitor m) {
            w.add(m.getZoll().toPlainString());
        } else if (a instanceof Drucker d) {
            w.addAll(List.of(d.getTonerTyp(), String.valueOf(d.isFarbdruck()),
                    d.letzteWartung().toString()));
        } else if (a instanceof Server s) {
            w.addAll(List.of(String.valueOf(s.getHeHoehe()), String.valueOf(s.getCpus()),
                    s.letzteWartung().toString()));
        }
        return w;
    }

    /** Woche 7: welcher AssetTyp gehoert zu diesem Objekt? */
    public static AssetTyp typVon(Asset a) {
        return AssetTyp.valueOf(a.getClass().getSimpleName().toUpperCase());
    }

    /** Woche 7: oeffentlich, damit XML- und JSON-Import ihn nutzen koennen. */
    public static AssetTyp typAus(String text) {
        try {
            return AssetTyp.valueOf(text.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unbekannter Geraetetyp: " + text.trim(), e);
        }
    }

    private static Asset erzeugen(AssetTyp typ, List<String> f, String quelle) {
        try {
            String inv = f.get(0).trim();
            String bez = f.get(1).trim();
            LocalDate kauf = LocalDate.parse(f.get(2).trim());
            BigDecimal preis = new BigDecimal(f.get(3).trim());

            // switch-Ausdruck ueber ein enum: vergisst man einen Typ,
            // meldet der Compiler einen Fehler (siehe Wochendokument 5)
            return switch (typ) {
                case NOTEBOOK -> new Notebook(inv, bez, kauf, preis,
                        Integer.parseInt(f.get(4).trim()), f.get(5).trim(),
                        LocalDate.parse(f.get(6).trim()));
                case MONITOR -> new Monitor(inv, bez, kauf, preis,
                        new BigDecimal(f.get(4).trim()));
                case DRUCKER -> new Drucker(inv, bez, kauf, preis,
                        f.get(4).trim(), jaNein(f.get(5)),
                        LocalDate.parse(f.get(6).trim()));
                case SERVER -> new Server(inv, bez, kauf, preis,
                        Integer.parseInt(f.get(4).trim()), Integer.parseInt(f.get(5).trim()),
                        LocalDate.parse(f.get(6).trim()));
            };
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new IllegalArgumentException("Ungueltiger Wert in " + quelle, e);
        }
    }

    /**
     * Woche 6, Arbeitsblatt 2: Boolean.parseBoolean("ja") liefert still
     * false - aus einem Farbdrucker wurde so unbemerkt ein S/W-Drucker.
     * Jetzt sind nur "true" und "false" erlaubt, alles andere ist ein Fehler.
     */
    private static boolean jaNein(String text) {
        return switch (text.trim().toLowerCase()) {
            case "true" -> true;
            case "false" -> false;
            default -> throw new IllegalArgumentException(
                    "Ungueltiger Wahrheitswert: " + text.trim() + " (erlaubt: true/false)");
        };
    }

    private static void pruefeFeldanzahl(AssetTyp typ, int anzahl, String wort, int zusatz) {
        int erwartet = typ.felder().size();
        if (anzahl != erwartet) {
            throw new IllegalArgumentException(typ + " erwartet " + (erwartet + zusatz)
                    + " " + wort + ", gefunden: " + (anzahl + zusatz));
        }
    }
}
