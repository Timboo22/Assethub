import java.nio.file.Path;
import java.util.Scanner;

import de.musterschule.assethub.schnittstelle.ImportErgebnis;
import de.musterschule.assethub.schnittstelle.csv.CsvImporter;
import de.musterschule.assethub.schnittstelle.rest.AssetHubServer;
import de.musterschule.assethub.service.AssetHubFassade;

/*
 * AssetHubW7Server.java - startet die REST-Schnittstelle (LF 11a, Woche 7)
 *
 * Laedt beim Start daten/inventar.csv, falls der Bestand leer ist
 * (immer bei assethub.speicher=inmemory). Beenden mit der Eingabetaste.
 */
public class AssetHubW7Server {

    public static final int PORT = 8080;

    public static void main(String[] args) throws Exception {
        AssetHubFassade hub = AssetHubFassade.ausKonfiguration();
        if (hub.alleAssets().isEmpty()) {
            ImportErgebnis e = new CsvImporter(hub).importieren(Path.of("daten", "inventar.csv"));
            System.out.println("Startbestand aus daten/inventar.csv: " + e.zusammenfassung());
        }

        AssetHubServer server = new AssetHubServer(hub);
        int port = server.starten(PORT);
        System.out.println("AssetHub-REST laeuft: http://localhost:" + port + AssetHubServer.BASIS);
        System.out.println("Beenden mit der Eingabetaste ...");

        new Scanner(System.in).nextLine();
        server.stoppen();
        System.out.println("Server gestoppt.");
    }
}
