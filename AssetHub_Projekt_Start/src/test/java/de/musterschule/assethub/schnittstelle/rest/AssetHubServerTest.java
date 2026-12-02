package de.musterschule.assethub.schnittstelle.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;

import de.musterschule.assethub.dao.fabrik.InMemoryDaoFactory;
import de.musterschule.assethub.schnittstelle.json.AssetJson;
import de.musterschule.assethub.service.AssetHubFassade;

/**
 * Woche 7, Teil D: REST-Schnittstelle von aussen getestet - ein echter
 * HTTP-Server auf einem freien Port (0), ein echter HttpClient.
 * Integrationstest: Server, Fassade, Factory und DAO arbeiten zusammen.
 */
class AssetHubServerTest {

    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private static final String MONITOR = """
            {"typ":"MONITOR","inventarnr":"MO-302","bezeichnung":"Eizo EV2795",
             "kaufdatum":"2025-08-01","kaufpreis":699.00,"zoll":27}""";

    private AssetHubServer server;
    private String basis;

    @BeforeEach
    void serverStarten() throws Exception {
        AssetHubFassade hub = new AssetHubFassade(new InMemoryDaoFactory());
        hub.erfassen("MONITOR;MO-300;Dell P2723DE;2022-05-10;329.00;27");
        server = new AssetHubServer(hub);
        int port = server.starten(0);
        basis = "http://localhost:" + port + AssetHubServer.BASIS;
    }

    @AfterEach
    void serverStoppen() {
        server.stoppen();
    }

    private HttpResponse<String> get(String pfad) throws Exception {
        return CLIENT.send(HttpRequest.newBuilder(URI.create(basis + pfad)).GET().build(),
                BodyHandlers.ofString());
    }

    private HttpResponse<String> post(String json) throws Exception {
        return CLIENT.send(HttpRequest.newBuilder(URI.create(basis))
                .header("Content-Type", "application/json")
                .POST(BodyPublishers.ofString(json)).build(), BodyHandlers.ofString());
    }

    @Test
    void getAlleLiefertJsonArray() throws Exception {
        HttpResponse<String> antwort = get("");

        assertEquals(200, antwort.statusCode());
        assertTrue(antwort.headers().firstValue("Content-Type").orElse("").startsWith("application/json"));
        JsonNode json = AssetJson.lesen(antwort.body());
        assertEquals(1, json.size());
        assertEquals("MO-300", json.get(0).get("inventarnr").asText());
    }

    @Test
    void unbekannteInventarnummerErgibt404() throws Exception {
        HttpResponse<String> antwort = get("/MO-999");

        assertEquals(404, antwort.statusCode());
        assertEquals("Kein Asset mit Inventarnummer 'MO-999' gefunden.",
                AssetJson.lesen(antwort.body()).get("fehler").asText());
    }

    @Test
    void postLegtAnUndLiefertLocation() throws Exception {
        HttpResponse<String> antwort = post(MONITOR);

        assertEquals(201, antwort.statusCode());
        assertEquals("/api/assets/MO-302", antwort.headers().firstValue("Location").orElseThrow());
        assertEquals(200, get("/MO-302").statusCode());
    }

    @Test
    void doppelteInventarnummerErgibt409() throws Exception {
        post(MONITOR);

        assertEquals(409, post(MONITOR).statusCode());
    }

    @Test
    void ungueltigeEingabeErgibt400() throws Exception {
        assertEquals(400, post("{\"typ\":\"MONITOR\",\"inventarnr\":\"MO-303\"}").statusCode());
        assertEquals(400, post("{\"typ\": MONITOR}").statusCode());
    }

    @Test
    void falscheMethodeErgibt405MitAllow() throws Exception {
        HttpResponse<String> antwort = CLIENT.send(HttpRequest.newBuilder(URI.create(basis + "/MO-300"))
                .PUT(BodyPublishers.noBody()).build(), BodyHandlers.ofString());

        assertEquals(405, antwort.statusCode());
        assertEquals("GET, DELETE", antwort.headers().firstValue("Allow").orElseThrow());   // seit AB 3
    }
}
