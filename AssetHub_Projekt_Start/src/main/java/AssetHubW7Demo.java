import java.io.StringWriter;
import java.nio.file.Path;
import java.util.List;

import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.schnittstelle.CsvFormat;
import de.musterschule.assethub.schnittstelle.ImportErgebnis;
import de.musterschule.assethub.schnittstelle.csv.CsvExporter;
import de.musterschule.assethub.schnittstelle.csv.CsvImporter;
import de.musterschule.assethub.schnittstelle.json.AssetJson;
import de.musterschule.assethub.service.AssetHubFassade;

/*
 * AssetHubW7Demo.java - Datenaustausch in AssetHub (LF 11a, Woche 7, Teil D)
 *
 * Arbeitsverzeichnis = Projektordner (Standard in NetBeans), damit der
 * Ordner daten/ gefunden wird. Laeuft ohne Datenbank.
 */
public class AssetHubW7Demo {

    public static void main(String[] args) throws Exception {
        AssetHubFassade hub = AssetHubFassade.ausKonfiguration();

        System.out.println("=== Schritt 1: CsvFormat - maskieren und zerlegen ===");
        for (String feld : List.of("Dell P2723DE", "HP EliteBook 840; mit Dock", "Samsung 32\" Curved")) {
            System.out.println(feld + "  ->  " + CsvFormat.maskieren(feld));
        }
        String zeile = "MONITOR;MO-301;\"Samsung 32\"\" Curved\";2024-11-04;389.00;32";
        System.out.println("split(\";\"):  " + zeile.split(";").length + " Teile");
        System.out.println("zerlegen():  " + CsvFormat.zerlegen(zeile));

        System.out.println();
        System.out.println("=== Schritt 2: CSV-Import ===");
        CsvImporter importer = new CsvImporter(hub);
        ImportErgebnis e1 = importer.importieren(Path.of("daten", "inventar.csv"));
        System.out.println("inventar.csv:             " + e1.zusammenfassung());
        ImportErgebnis e2 = importer.importieren(Path.of("daten", "inventar_mit_fehlern.csv"));
        System.out.println("inventar_mit_fehlern.csv: " + e2.zusammenfassung());
        e2.fehler().forEach(f -> System.out.println("  " + f));

        System.out.println();
        System.out.println("=== Schritt 3: CSV-Export ===");
        StringWriter csv = new StringWriter();
        new CsvExporter().exportieren(hub.alleAssets(), csv);
        System.out.print(csv);

        System.out.println();
        System.out.println("=== Schritt 4: JSON mit Jackson ===");
        Asset mo301 = hub.findeAsset("MO-301");
        String json = AssetJson.text(AssetJson.alsJson(mo301));
        System.out.println(json);

        System.out.println();
        System.out.println("=== Schritt 5: Rundreise JSON -> Asset ===");
        Asset zurueck = AssetJson.ausJson(AssetJson.lesen(json));
        System.out.println("gleiches Asset?   " + zurueck.equals(mo301));
        System.out.println("gleiche Zeile?    " + AssetFactory.zuZeile(zurueck).equals(AssetFactory.zuZeile(mo301)));
        try {
            AssetJson.ausJson(AssetJson.lesen("{\"typ\":\"MONITOR\",\"inventarnr\":\"MO-9\"}"));
        } catch (IllegalArgumentException e) {
            System.out.println("Abgefangen: " + e.getMessage());
        }
    }
}
