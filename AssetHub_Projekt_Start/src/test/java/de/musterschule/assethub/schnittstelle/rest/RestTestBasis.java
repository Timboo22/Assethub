package de.musterschule.assethub.schnittstelle.rest;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import de.musterschule.assethub.dao.fabrik.InMemoryDaoFactory;
import de.musterschule.assethub.service.AssetHubFassade;

/**
 * Musterloesung AB 3-5: gemeinsamer Aufbau aller REST-Tests (Vererbung
 * aus Woche 1 - auch in Testklassen sinnvoll). Startbestand: ein
 * Notebook, ein Monitor, ein Drucker.
 */
abstract class RestTestBasis {

    static final HttpClient CLIENT = HttpClient.newHttpClient();

    AssetHubFassade hub;
    AssetHubServer server;
    String basis;

    @BeforeEach
    void serverStarten() throws Exception {
        hub = new AssetHubFassade(new InMemoryDaoFactory());
        hub.erfassen("NOTEBOOK;NB-200;Lenovo ThinkPad T14;2024-03-01;1199.00;16;SN-T14-200;2025-03-01");
        hub.erfassen("MONITOR;MO-300;Dell P2723DE;2022-05-10;329.00;27");
        hub.erfassen("DRUCKER;DR-400;HP LaserJet M404;2021-11-02;289.00;CF259X;false;2026-03-15");
        server = new AssetHubServer(hub);
        basis = "http://localhost:" + server.starten(0) + AssetHubServer.BASIS;
    }

    @AfterEach
    void serverStoppen() {
        server.stoppen();
    }

    HttpResponse<String> senden(String methode, String pfad, String json) throws Exception {
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(basis + pfad));
        if (json == null) {
            b.method(methode, BodyPublishers.noBody());
        } else {
            b.header("Content-Type", "application/json").method(methode, BodyPublishers.ofString(json));
        }
        return CLIENT.send(b.build(), BodyHandlers.ofString());
    }
}
