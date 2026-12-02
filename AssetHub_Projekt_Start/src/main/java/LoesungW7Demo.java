import java.io.StringWriter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.nio.file.Path;

import de.musterschule.assethub.dao.fabrik.InMemoryDaoFactory;
import de.musterschule.assethub.schnittstelle.ImportErgebnis;
import de.musterschule.assethub.schnittstelle.csv.CsvImporter;
import de.musterschule.assethub.schnittstelle.rest.AssetHubServer;
import de.musterschule.assethub.schnittstelle.xml.XmlExporter;
import de.musterschule.assethub.schnittstelle.xml.XmlImporter;
import de.musterschule.assethub.service.AssetHubFassade;

/*
 * LoesungW7Demo.java - prueft die Musterloesungen der Arbeitsblaetter 1-5
 * (Lehrerexemplar, LF 11a, Woche 7). Arbeitsverzeichnis = Projektordner.
 */
public class LoesungW7Demo {

    static final HttpClient CLIENT = HttpClient.newHttpClient();
    static String basis;

    public static void main(String[] args) throws Exception {
        AssetHubFassade hub = new AssetHubFassade(new InMemoryDaoFactory());
        CsvImporter csv = new CsvImporter(hub);

        System.out.println("=== AB 1: Excel-Datei mit BOM ===");
        ImportErgebnis excel = csv.importieren(Path.of("daten", "inventar_excel.csv"));
        System.out.println("inventar_excel.csv: " + excel.zusammenfassung());
        csv.importieren(Path.of("daten", "inventar.csv"));

        System.out.println();
        System.out.println("=== AB 2: XML-Export und Rundreise ===");
        Path xmlDatei = Path.of("daten", "inventar_export.xml");
        new XmlExporter().exportieren(hub.alleAssets(), xmlDatei);
        AssetHubFassade zweiter = new AssetHubFassade(new InMemoryDaoFactory());
        ImportErgebnis xml = new XmlImporter(zweiter).importieren(xmlDatei);
        System.out.println(xmlDatei + " geschrieben, wieder eingelesen: " + xml.zusammenfassung());
        StringWriter auszug = new StringWriter();
        new XmlExporter().exportieren(hub.alleAssets().subList(3, 5), auszug);
        System.out.print(auszug);

        AssetHubServer server = new AssetHubServer(hub);
        basis = "http://localhost:" + server.starten(0) + AssetHubServer.BASIS;

        System.out.println();
        System.out.println("=== AB 3: DELETE ===");
        anfrage("DELETE", "/DR-400", null, null);
        anfrage("DELETE", "/DR-400", null, null);

        System.out.println();
        System.out.println("=== AB 4: Ausleihe ===");
        String mia = "{\"personalnr\":\"P-017\",\"name\":\"Mia Schulz\",\"abteilung\":\"Vertrieb\",\"tage\":14}";
        anfrage("POST", "/NB-200/ausleihe", mia, null);
        anfrage("POST", "/NB-200/ausleihe", mia, null);
        anfrage("DELETE", "/NB-200", null, null);
        anfrage("POST", "/DR-401/ausleihe", mia, null);
        anfrage("POST", "/MO-300/ausleihe", mia.replace("14", "120"), null);
        anfrage("DELETE", "/NB-200/ausleihe", null, null);

        System.out.println();
        System.out.println("=== AB 5: Accept-Header ===");
        anfrage("GET", "", null, "text/csv");
        anfrage("GET", "", null, "image/png");
        server.stoppen();
    }

    static void anfrage(String methode, String pfad, String json, String accept) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(basis + pfad));
        if (accept != null) {
            b.header("Accept", accept);
        }
        if (json != null) {
            b.header("Content-Type", "application/json").method(methode, BodyPublishers.ofString(json));
        } else {
            b.method(methode, BodyPublishers.noBody());
        }
        HttpResponse<String> a = CLIENT.send(b.build(), BodyHandlers.ofString());
        String koerper = a.body().replaceAll("\\s*\\n\\s*(?=[\"}\\]])", " ").replaceAll("\\{\\s+", "{ ");
        System.out.println(methode + " " + AssetHubServer.BASIS + pfad
                + (accept != null ? "  (Accept: " + accept + ")" : "")
                + "\n  -> " + a.statusCode() + (koerper.isEmpty() ? "  (kein Koerper)" : "  " + koerper.strip()));
    }
}
