package de.musterschule.assethub.schnittstelle.csv;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.model.Asset;

/**
 * Woche 7: schreibt Assets im Zeilenformat der AssetFactory. Jede
 * exportierte Zeile laesst sich mit CsvImporter wieder einlesen
 * ("Rundreise": Export -> Import ergibt dieselben Objekte).
 */
public class CsvExporter {

    public static final String KOPFZEILE = "# AssetHub-Export - TYP;inventarnr;bezeichnung;"
            + "kaufdatum;kaufpreis;typabhaengige Felder";

    public void exportieren(List<Asset> assets, Writer ziel) throws IOException {
        ziel.write(KOPFZEILE);
        ziel.write('\n');
        for (Asset a : assets) {
            ziel.write(AssetFactory.zuZeile(a));
            ziel.write('\n');
        }
        ziel.flush();
    }

    public void exportieren(List<Asset> assets, Path datei) throws IOException {
        try (Writer w = Files.newBufferedWriter(datei, StandardCharsets.UTF_8)) {
            exportieren(assets, w);
        }
    }
}
