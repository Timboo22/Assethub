import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;

/*
 * AssetHubW7Client.java - spricht die REST-Schnittstelle mit dem
 * HttpClient des JDK an (LF 11a, Woche 7). Vorher AssetHubW7Server
 * starten!
 */
public class AssetHubW7Client {

    static final String BASIS = "http://localhost:8080/api/assets";
    static final HttpClient CLIENT = HttpClient.newHttpClient();

    public static void main(String[] args) throws Exception {
        anfrage("1) Ein Geraet lesen", HttpRequest.newBuilder(URI.create(BASIS + "/MO-300")).GET());

        anfrage("2) Unbekannte Inventarnummer",
                HttpRequest.newBuilder(URI.create(BASIS + "/MO-999")).GET());

        String neu = """
                {"typ":"MONITOR","inventarnr":"MO-302","bezeichnung":"Eizo EV2795",
                 "kaufdatum":"2025-08-01","kaufpreis":699.00,"zoll":27}""";
        anfrage("3) Neuen Monitor anlegen", json(HttpRequest.newBuilder(URI.create(BASIS)), neu));

        anfrage("4) Dieselbe Inventarnummer noch einmal",
                json(HttpRequest.newBuilder(URI.create(BASIS)), neu));

        anfrage("5) Pflichtfeld fehlt", json(HttpRequest.newBuilder(URI.create(BASIS)),
                "{\"typ\":\"MONITOR\",\"inventarnr\":\"MO-303\"}"));

        anfrage("6) Kein gueltiges JSON", json(HttpRequest.newBuilder(URI.create(BASIS)),
                "{\"typ\": MONITOR}"));

        anfrage("7) Falsche Methode",
                HttpRequest.newBuilder(URI.create(BASIS + "/MO-300")).PUT(BodyPublishers.noBody()));
    }

    static HttpRequest.Builder json(HttpRequest.Builder b, String koerper) {
        return b.header("Content-Type", "application/json").POST(BodyPublishers.ofString(koerper));
    }

    static void anfrage(String titel, HttpRequest.Builder b) throws Exception {
        HttpRequest req = b.build();
        HttpResponse<String> antwort = CLIENT.send(req, BodyHandlers.ofString());
        System.out.println("=== " + titel + ": " + req.method() + " " + req.uri().getPath());
        System.out.println("Status " + antwort.statusCode()
                + antwort.headers().firstValue("Location").map(l -> ", Location: " + l).orElse(""));
        System.out.println(antwort.body());
        System.out.println();
    }
}
