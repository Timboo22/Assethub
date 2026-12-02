package de.musterschule.assethub.schnittstelle.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Musterloesung Arbeitsblatt 5: ein Endpunkt, drei Formate (Accept).
 */
class FormatVerhandlungTest extends RestTestBasis {

    private HttpResponse<String> getMitAccept(String accept) throws Exception {
        return CLIENT.send(HttpRequest.newBuilder(URI.create(basis))
                .header("Accept", accept).GET().build(), BodyHandlers.ofString());
    }

    @ParameterizedTest(name = "Accept: {0} -> {1}")
    @CsvSource(delimiter = '|', value = {
        "application/json                                   | application/json",
        "text/csv                                           | text/csv",
        "application/xml                                    | application/xml",
        "*/*                                                | application/json",
        "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8 | application/json"
    })
    void contentTypePasstZumAccept(String accept, String erwartet) throws Exception {
        HttpResponse<String> antwort = getMitAccept(accept);

        assertEquals(200, antwort.statusCode());
        assertEquals(erwartet + "; charset=utf-8", antwort.headers().firstValue("Content-Type").orElseThrow());
    }

    @Test
    void csvAntwortIstWiederImportierbar() throws Exception {
        String csv = getMitAccept("text/csv").body();

        assertTrue(csv.contains("MONITOR;MO-300;Dell P2723DE;2022-05-10;329.00;27\n"), csv);
    }

    @Test
    void unbekanntesFormatErgibt406() throws Exception {
        assertEquals(406, getMitAccept("image/png").statusCode());
    }
}
