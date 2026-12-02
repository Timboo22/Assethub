package de.musterschule.assethub.schnittstelle.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.http.HttpResponse;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;

import de.musterschule.assethub.schnittstelle.json.AssetJson;

/**
 * Musterloesung Arbeitsblatt 4: POST/DELETE /api/assets/{nr}/ausleihe
 */
class AusleiheRestTest extends RestTestBasis {

    private static final String MIA = """
            {"personalnr":"P-017","name":"Mia Schulz","abteilung":"Vertrieb","tage":14}""";

    @Test
    void ausleihenUndZurueckgeben() throws Exception {
        HttpResponse<String> aus = senden("POST", "/NB-200/ausleihe", MIA);
        assertEquals(200, aus.statusCode());
        assertFalse(AssetJson.lesen(aus.body()).get("verfuegbar").asBoolean());

        HttpResponse<String> zurueck = senden("DELETE", "/NB-200/ausleihe", null);
        assertEquals(200, zurueck.statusCode());
        assertTrue(AssetJson.lesen(zurueck.body()).get("verfuegbar").asBoolean());
    }

    @Test
    void zweiteAusleiheErgibt409() throws Exception {
        senden("POST", "/MO-300/ausleihe", MIA);

        HttpResponse<String> antwort = senden("POST", "/MO-300/ausleihe", MIA);

        assertEquals(409, antwort.statusCode());
        assertEquals("Geraet ist bereits an Mia Schulz verliehen",
                AssetJson.lesen(antwort.body()).get("fehler").asText());
    }

    @Test
    void rueckgabeOhneAusleiheErgibt409() throws Exception {
        assertEquals(409, senden("DELETE", "/MO-300/ausleihe", null).statusCode());
    }

    @ParameterizedTest(name = "{0} {1} -> {3}")
    @CsvSource(delimiter = '|', value = {
        "POST | /XX-1/ausleihe  | {\"personalnr\":\"P-1\",\"name\":\"A\",\"abteilung\":\"IT\",\"tage\":7}  | 404",
        "POST | /DR-400/ausleihe| {\"personalnr\":\"P-1\",\"name\":\"A\",\"abteilung\":\"IT\",\"tage\":7}  | 400",
        "POST | /NB-200/ausleihe| {\"personalnr\":\"P-1\",\"name\":\"A\",\"abteilung\":\"IT\",\"tage\":91} | 400",
        "POST | /NB-200/ausleihe| {\"personalnr\":\"P-1\",\"name\":\"A\",\"abteilung\":\"IT\",\"tage\":\"7\"}| 400",
        "POST | /NB-200/ausleihe| {\"personalnr\":\"P-1\",\"abteilung\":\"IT\",\"tage\":7}                | 400",
        "GET  | /NB-200/ausleihe| {}                                                                     | 405"
    })
    void fehlerfaelle(String methode, String pfad, String json, int status) throws Exception {
        assertEquals(status, senden(methode, pfad, methode.equals("GET") ? null : json).statusCode());
    }
}
