package de.musterschule.assethub.schnittstelle.csv;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.schnittstelle.ImportErgebnis;
import de.musterschule.assethub.service.AssetHubFassade;

/**
 * Woche 7: liest eine CSV-Datei zeilenweise und erfasst jedes Geraet
 * ueber die Fassade. Leerzeilen und Kommentarzeilen (#) werden
 * uebersprungen. Ein Fehler in einer Zeile wird notiert, der Import
 * laeuft mit der naechsten Zeile weiter.
 */
public class CsvImporter {

    private static final char BOM = '\uFEFF';

    private final AssetHubFassade fassade;

    public CsvImporter(AssetHubFassade fassade) {
        this.fassade = fassade;
    }

    public ImportErgebnis importieren(Reader quelle) throws IOException {
        List<Asset> importiert = new ArrayList<>();
        List<String> fehler = new ArrayList<>();
        BufferedReader in = new BufferedReader(quelle);
        String zeile;
        int nr = 0;
        while ((zeile = in.readLine()) != null) {
            nr++;
            if (nr == 1 && !zeile.isEmpty() && zeile.charAt(0) == BOM) {
                zeile = zeile.substring(1);   // Excel: "CSV UTF-8" beginnt mit BOM
            }
            if (zeile.isBlank() || zeile.startsWith("#")) {
                continue;
            }
            try {
                importiert.add(fassade.erfassen(zeile));
            } catch (IllegalArgumentException | UnsupportedOperationException e) {
                fehler.add("Zeile " + nr + ": " + e.getMessage());
            }
        }
        return new ImportErgebnis(importiert, fehler);
    }

    public ImportErgebnis importieren(Path datei) throws IOException {
        try (Reader r = Files.newBufferedReader(datei, StandardCharsets.UTF_8)) {
            return importieren(r);
        }
    }
}
