package de.musterschule.assethub.service;

import java.util.ArrayList;
import java.util.List;

import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.model.Ausleihbar;
import de.musterschule.assethub.model.Mitarbeiter;

/**
 * Derselbe Bestand wie in daten/bestand_w8.csv und dieselben Ausleihen
 * wie in AssetHubW8Demo - fest im Test, damit er ohne Datei laeuft.
 */
final class Testbestand {

    private Testbestand() {
    }

    static List<Asset> wieInDerDemo() {
        List<Asset> bestand = new ArrayList<>();
        for (String zeile : List.of(
                "NOTEBOOK;NB-200;Lenovo ThinkPad T14;2024-03-01;1199.00;16;SN-T14-200;2025-03-01",
                "NOTEBOOK;NB-201;Dell Latitude 5440;2023-09-15;1099.00;32;SN-L54-201;2025-09-01",
                "NOTEBOOK;NB-202;\"HP EliteBook 840; mit Dock\";2025-02-10;1349.00;32;SN-HP-202;2026-02-10",
                "MONITOR;MO-300;Dell P2723DE;2022-05-10;329.00;27",
                "MONITOR;MO-301;\"Samsung 32\"\" Curved\";2024-11-04;389.00;32",
                "DRUCKER;DR-400;HP LaserJet M404;2021-11-02;289.00;CF259X;false;2026-03-15",
                "DRUCKER;DR-401;Brother MFC-L8900;2023-06-20;649.00;TN-423;true;2026-06-01",
                "DRUCKER;DR-402;Kyocera ECOSYS P2040;2024-01-10;259.00;TK-1160;false;2026-06-15",
                "SERVER;SV-500;Dell PowerEdge R450;2023-04-01;4890.00;1;2;2026-07-01")) {
            bestand.add(AssetFactory.ausZeile(zeile));
        }
        Mitarbeiter anna = new Mitarbeiter("P-1001", "Anna Berger", "Vertrieb");
        Mitarbeiter jonas = new Mitarbeiter("P-1002", "Jonas Weber", "Einkauf");
        Mitarbeiter lea = new Mitarbeiter("P-1003", "Lea Schulz", "IT");
        ausleihen(bestand, "NB-200", anna, 29);
        ausleihen(bestand, "NB-201", jonas, 14);
        ausleihen(bestand, "MO-300", anna, 57);
        ausleihen(bestand, "MO-301", lea, 90);
        return bestand;
    }

    private static void ausleihen(List<Asset> bestand, String inventarnr, Mitarbeiter m, int tage) {
        for (Asset a : bestand) {
            if (a.getInventarnr().equals(inventarnr)) {
                ((Ausleihbar) a).ausleihenAn(m, tage);
            }
        }
    }
}
