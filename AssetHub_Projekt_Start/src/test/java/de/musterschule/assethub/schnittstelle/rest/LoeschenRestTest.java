package de.musterschule.assethub.schnittstelle.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.http.HttpResponse;

import org.junit.jupiter.api.Test;

import de.musterschule.assethub.model.Mitarbeiter;

/**
 * Musterloesung Arbeitsblatt 3: DELETE /api/assets/{inventarnr}
 */
class LoeschenRestTest extends RestTestBasis {

    @Test
    void loeschenErgibt204UndDanach404() throws Exception {
        HttpResponse<String> antwort = senden("DELETE", "/DR-400", null);

        assertEquals(204, antwort.statusCode());
        assertTrue(antwort.body().isEmpty(), "204 hat keinen Koerper");
        assertEquals(404, senden("GET", "/DR-400", null).statusCode());
    }

    @Test
    void zweimalLoeschenErgibtBeimZweitenMal404() throws Exception {
        senden("DELETE", "/MO-300", null);

        assertEquals(404, senden("DELETE", "/MO-300", null).statusCode());
    }

    @Test
    void verliehenesGeraetErgibt409() throws Exception {
        hub.notebookAusleihen("NB-200", new Mitarbeiter("P-017", "Mia Schulz", "Vertrieb"), 14);

        assertEquals(409, senden("DELETE", "/NB-200", null).statusCode());
        assertEquals(200, senden("GET", "/NB-200", null).statusCode());
    }
}
