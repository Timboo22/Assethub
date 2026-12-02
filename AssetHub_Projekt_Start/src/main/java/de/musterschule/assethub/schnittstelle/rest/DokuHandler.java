package de.musterschule.assethub.schnittstelle.rest;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

/**
 * Projekt Reservierung: liefert die API-Dokumentation aus.
 *
 *   /openapi.yaml   die Spezifikation (src/main/resources/openapi.yaml)
 *   /doku/          Swagger UI (src/main/resources/doku/), liest /openapi.yaml
 *
 * Alles liegt im Projekt - keine Installation, kein Internet noetig.
 * Weil Swagger UI vom selben Server kommt wie die API, funktioniert
 * "Try it out" ohne CORS-Probleme.
 */
public class DokuHandler implements HttpHandler {

    public static final String DOKU = "/doku";
    public static final String SPEZIFIKATION = "/openapi.yaml";

    @Override
    public void handle(HttpExchange ex) throws IOException {
        try {
            String pfad = ex.getRequestURI().getPath();
            if (!ex.getRequestMethod().equals("GET")) {
                AssetHubServer.methodeNichtErlaubt(ex, "GET");
            } else if (pfad.equals(SPEZIFIKATION)) {
                ausliefern(ex, "/openapi.yaml", "application/yaml; charset=utf-8");
            } else if (pfad.equals(DOKU)) {
                ex.getResponseHeaders().set("Location", DOKU + "/");
                ex.sendResponseHeaders(301, -1);
            } else if (pfad.equals(DOKU + "/")) {
                ausliefern(ex, "/doku/index.html", "text/html; charset=utf-8");
            } else if (pfad.matches(DOKU + "/[A-Za-z0-9._-]+")) {
                String datei = pfad.substring(DOKU.length());
                ausliefern(ex, "/doku" + datei, typ(datei));
            } else {
                AssetHubServer.fehler(ex, 404, "Unbekannter Pfad: " + pfad);
            }
        } finally {
            ex.close();
        }
    }

    private static void ausliefern(HttpExchange ex, String ressource, String typ) throws IOException {
        try (InputStream in = DokuHandler.class.getResourceAsStream(ressource)) {
            if (in == null) {
                AssetHubServer.fehler(ex, 404, "Datei fehlt im Projekt: src/main/resources" + ressource);
                return;
            }
            byte[] bytes = in.readAllBytes();
            ex.getResponseHeaders().set("Content-Type", typ);
            ex.sendResponseHeaders(200, bytes.length);
            try (OutputStream out = ex.getResponseBody()) {
                out.write(bytes);
            }
        }
    }

    private static String typ(String datei) {
        if (datei.endsWith(".js")) {
            return "text/javascript; charset=utf-8";
        }
        if (datei.endsWith(".css")) {
            return "text/css; charset=utf-8";
        }
        if (datei.endsWith(".png")) {
            return "image/png";
        }
        if (datei.endsWith(".html")) {
            return "text/html; charset=utf-8";
        }
        return "text/plain; charset=utf-8";
    }
}
