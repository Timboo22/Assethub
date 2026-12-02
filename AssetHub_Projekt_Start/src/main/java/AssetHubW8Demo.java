import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.model.Ausleihbar;
import de.musterschule.assethub.model.Mitarbeiter;
import de.musterschule.assethub.service.Statusbericht;

/*
 * AssetHubW8Demo.java - Statusbericht fuer die IT-Leitung (LF 11a, Woche 8)
 *
 * Liest den Bestand aus daten/bestand_w8.csv, verleiht einige Geraete
 * (Ausleihbeginn ist immer der Stichtag 01.09.2026) und gibt den
 * Statusbericht zum 15.11.2026 mit 30 Tagen Vorlauf aus.
 * Arbeitsverzeichnis = Projektordner (Standard in NetBeans).
 */
public class AssetHubW8Demo {

    public static void main(String[] args) throws IOException {
        List<Asset> bestand = einlesen(Path.of("daten", "bestand_w8.csv"));

        Mitarbeiter anna = new Mitarbeiter("P-1001", "Anna Berger", "Vertrieb");
        Mitarbeiter jonas = new Mitarbeiter("P-1002", "Jonas Weber", "Einkauf");
        Mitarbeiter lea = new Mitarbeiter("P-1003", "Lea Schulz", "IT");
        ausleihen(bestand, "NB-200", anna, 29);    // zurueck bis 30.09.2026
        ausleihen(bestand, "NB-201", jonas, 14);   // zurueck bis 15.09.2026
        ausleihen(bestand, "MO-300", anna, 57);    // zurueck bis 28.10.2026
        ausleihen(bestand, "MO-301", lea, 90);     // zurueck bis 30.11.2026

        Statusbericht bericht = new Statusbericht(bestand);
        for (String zeile : bericht.erstellen(LocalDate.of(2026, 11, 15), 30)) {
            System.out.println(zeile);
        }
    }

    /** Liest alle Geraete; Leerzeilen und Kommentarzeilen (#) zaehlen nicht. */
    static List<Asset> einlesen(Path datei) throws IOException {
        List<Asset> bestand = new ArrayList<>();
        for (String zeile : Files.readAllLines(datei, StandardCharsets.UTF_8)) {
            if (!zeile.isBlank() && !zeile.startsWith("#")) {
                bestand.add(AssetFactory.ausZeile(zeile));
            }
        }
        return bestand;
    }

    static void ausleihen(List<Asset> bestand, String inventarnr, Mitarbeiter m, int tage) {
        for (Asset a : bestand) {
            if (a.getInventarnr().equals(inventarnr)) {
                ((Ausleihbar) a).ausleihenAn(m, tage);
                return;
            }
        }
        throw new IllegalArgumentException("Nicht im Bestand: " + inventarnr);
    }
}
