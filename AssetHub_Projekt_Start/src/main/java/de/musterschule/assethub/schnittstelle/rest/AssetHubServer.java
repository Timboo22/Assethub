package de.musterschule.assethub.schnittstelle.rest;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.StringWriter;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.exception.PersistenzException;
import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.model.Mitarbeiter;
import de.musterschule.assethub.schnittstelle.csv.CsvExporter;
import de.musterschule.assethub.schnittstelle.json.AssetJson;
import de.musterschule.assethub.schnittstelle.xml.XmlExporter;
import de.musterschule.assethub.service.AssetHubFassade;

/**
 * Woche 7: REST-Schnittstelle von AssetHub mit dem HTTP-Server, der im
 * JDK enthalten ist (com.sun.net.httpserver) - keine Installation
 * noetig, laeuft nur auf diesem Rechner (localhost).
 *
 *   GET    /api/assets              alle Geraete           200 / 406
 *   GET    /api/assets/{inventarnr} ein Geraet             200 / 404
 *   POST   /api/assets              Geraet anlegen (JSON)  201 / 400 / 409
 *   DELETE /api/assets/{inventarnr} Geraet loeschen        204 / 404 / 409   (AB 3)
 *   POST   /api/assets/{nr}/ausleihe   ausleihen           200 / 400 / 404 / 409 (AB 4)
 *   DELETE /api/assets/{nr}/ausleihe   zurueckgeben        200 / 404 / 409       (AB 4)
 *
 * GET /api/assets liefert je nach Accept-Header JSON, CSV oder XML (AB 5).
 *
 * Projekt: /openapi.yaml und /doku/ (DokuHandler, Swagger UI). Die
 * Hilfsmethoden antworten, fehler, koerperLesen und methodeNichtErlaubt
 * sind paketweit sichtbar, damit weitere Handler sie nutzen koennen.
 *
 * Der Server ruft NUR die Fassade auf (Woche 5) - er kennt weder DAOs
 * noch Datenbank. Anfragen werden nacheinander bearbeitet (ein Thread),
 * weil die Fassade nicht fuer gleichzeitige Zugriffe gebaut ist.
 */
public class AssetHubServer {

    public static final String BASIS = "/api/assets";

    private static final Logger LOG = Logger.getLogger(AssetHubServer.class.getName());

    private final AssetHubFassade fassade;
    private HttpServer server;

    public AssetHubServer(AssetHubFassade fassade) {
        this.fassade = fassade;
    }

    /**
     * Startet den Server. Port 0 bedeutet "irgendein freier Port" -
     * praktisch fuer Tests. Rueckgabe: der tatsaechlich belegte Port.
     */
    public int starten(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", port), 0);
        server.createContext(BASIS, this::bearbeiten);
        // Projekt: API-Dokumentation (Swagger UI) unter /doku/, Spezifikation unter /openapi.yaml
        server.createContext(DokuHandler.DOKU, new DokuHandler());
        server.createContext(DokuHandler.SPEZIFIKATION, new DokuHandler());
        server.start();
        return server.getAddress().getPort();
    }

    public void stoppen() {
        server.stop(0);
    }

    // ---------------------------------------------------------------
    // Verteiler: welche Methode auf welchem Pfad?
    // ---------------------------------------------------------------
    private void bearbeiten(HttpExchange ex) throws IOException {
        try {
            String rest = ex.getRequestURI().getPath().substring(BASIS.length());
            String methode = ex.getRequestMethod();

            if (rest.isEmpty() || rest.equals("/")) {
                switch (methode) {
                    case "GET" -> alleLiefern(ex);
                    case "POST" -> anlegen(ex);
                    default -> methodeNichtErlaubt(ex, "GET, POST");
                }
            } else if (rest.matches("/[^/]+")) {
                String inventarnr = rest.substring(1);
                switch (methode) {
                    case "GET" -> antworten(ex, 200, AssetJson.alsJson(fassade.findeAsset(inventarnr)));
                    case "DELETE" -> loeschen(ex, inventarnr);
                    default -> methodeNichtErlaubt(ex, "GET, DELETE");
                }
            } else if (rest.matches("/[^/]+/ausleihe")) {
                String inventarnr = rest.substring(1, rest.length() - "/ausleihe".length());
                switch (methode) {
                    case "POST" -> ausleihen(ex, inventarnr);
                    case "DELETE" -> zurueckgeben(ex, inventarnr);
                    default -> methodeNichtErlaubt(ex, "POST, DELETE");
                }
            } else {
                fehler(ex, 404, "Unbekannter Pfad: " + ex.getRequestURI().getPath());
            }
        } catch (AssetNotFoundException e) {
            fehler(ex, 404, e.getMessage());
        } catch (IllegalArgumentException e) {
            fehler(ex, 400, e.getMessage());
        } catch (IllegalStateException e) {
            fehler(ex, 409, e.getMessage());      // AB 3/4: Zustand passt nicht
        } catch (UnsupportedOperationException e) {
            fehler(ex, 501, e.getMessage());      // z.B. Server: noch kein DAO
        } catch (PersistenzException e) {
            LOG.log(Level.SEVERE, "Fehler der Datenhaltung", e);
            fehler(ex, 500, "Interner Fehler der Datenhaltung");   // keine Details nach aussen!
        } finally {
            ex.close();
        }
    }

    // ---------------------------------------------------------------
    // POST /api/assets
    // ---------------------------------------------------------------
    private void anlegen(HttpExchange ex) throws IOException {
        JsonNode eingabe = AssetJson.lesen(koerperLesen(ex));
        Asset neu = AssetJson.ausJson(eingabe);
        if (existiert(neu.getInventarnr())) {
            fehler(ex, 409, "Inventarnummer " + neu.getInventarnr() + " ist bereits vergeben");
            return;
        }
        fassade.erfassen(neu);
        ex.getResponseHeaders().set("Location", BASIS + "/" + neu.getInventarnr());
        antworten(ex, 201, AssetJson.alsJson(neu));
    }

    // ---------------------------------------------------------------
    // GET /api/assets - Musterloesung Arbeitsblatt 5 (Accept-Header)
    // ---------------------------------------------------------------
    private void alleLiefern(HttpExchange ex) throws IOException {
        List<Asset> alle = fassade.alleAssets();
        String format = gewuenschtesFormat(ex.getRequestHeaders().getFirst("Accept"));
        switch (format) {
            case "text/csv" -> {
                StringWriter csv = new StringWriter();
                new CsvExporter().exportieren(alle, csv);
                senden(ex, 200, "text/csv; charset=utf-8", csv.toString());
            }
            case "application/xml" -> {
                StringWriter xml = new StringWriter();
                new XmlExporter().exportieren(alle, xml);
                senden(ex, 200, "application/xml; charset=utf-8", xml.toString());
            }
            case "application/json" -> antworten(ex, 200, AssetJson.alsJson(alle));
            default -> fehler(ex, 406, "Format " + format
                    + " wird nicht angeboten (moeglich: application/json, text/csv, application/xml)");
        }
    }

    /**
     * Vereinfachte Auswertung: nur der ERSTE Eintrag im Accept-Header
     * zaehlt, Gewichte (q=0.9) werden ignoriert. Fehlt der Header oder
     * ist alles erlaubt, gibt es JSON. Ein Browser sendet zuerst
     * text/html und bekommt deshalb ebenfalls JSON.
     */
    static String gewuenschtesFormat(String accept) {
        if (accept == null || accept.isBlank()) {
            return "application/json";
        }
        String erster = accept.split(",")[0].split(";")[0].trim().toLowerCase();
        return switch (erster) {
            case "*/*", "text/html", "application/json" -> "application/json";
            default -> erster;
        };
    }

    // ---------------------------------------------------------------
    // DELETE /api/assets/{inventarnr} - Musterloesung Arbeitsblatt 3
    // ---------------------------------------------------------------
    private void loeschen(HttpExchange ex, String inventarnr)
            throws IOException, AssetNotFoundException {
        fassade.loeschen(inventarnr);
        ex.sendResponseHeaders(204, -1);    // 204 No Content: kein Koerper
    }

    // ---------------------------------------------------------------
    // /api/assets/{inventarnr}/ausleihe - Musterloesung Arbeitsblatt 4
    // ---------------------------------------------------------------
    private void ausleihen(HttpExchange ex, String inventarnr)
            throws IOException, AssetNotFoundException {
        JsonNode eingabe = AssetJson.lesen(koerperLesen(ex));
        Mitarbeiter m = new Mitarbeiter(
                AssetJson.pflichtwert(eingabe, "personalnr"),
                AssetJson.pflichtwert(eingabe, "name"),
                AssetJson.pflichtwert(eingabe, "abteilung"));
        JsonNode tage = eingabe.get("tage");
        if (tage == null || !tage.isIntegralNumber()) {
            throw new IllegalArgumentException("Feld 'tage' muss eine ganze Zahl sein");
        }
        fassade.ausleihen(inventarnr, m, tage.asInt());
        antworten(ex, 200, AssetJson.alsJson(fassade.findeAsset(inventarnr)));
    }

    private void zurueckgeben(HttpExchange ex, String inventarnr)
            throws IOException, AssetNotFoundException {
        fassade.zurueckgeben(inventarnr);
        antworten(ex, 200, AssetJson.alsJson(fassade.findeAsset(inventarnr)));
    }

    private boolean existiert(String inventarnr) {
        try {
            fassade.findeAsset(inventarnr);
            return true;
        } catch (AssetNotFoundException e) {
            return false;
        }
    }

    // ---------------------------------------------------------------
    // Hilfsmethoden: Anfrage lesen, Antwort senden
    // ---------------------------------------------------------------
    static String koerperLesen(HttpExchange ex) throws IOException {
        try (InputStream in = ex.getRequestBody()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    static void antworten(HttpExchange ex, int status, JsonNode json) throws IOException {
        senden(ex, status, "application/json; charset=utf-8", AssetJson.text(json));
    }

    static void senden(HttpExchange ex, int status, String contentType, String text)
            throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", contentType);
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }

    static void fehler(HttpExchange ex, int status, String meldung) throws IOException {
        ObjectNode json = AssetJson.objekt();
        json.put("status", status);
        json.put("fehler", meldung);
        antworten(ex, status, json);
    }

    static void methodeNichtErlaubt(HttpExchange ex, String erlaubt) throws IOException {
        ex.getResponseHeaders().set("Allow", erlaubt);
        fehler(ex, 405, "Methode " + ex.getRequestMethod() + " hier nicht erlaubt (erlaubt: "
                + erlaubt + ")");
    }
}
