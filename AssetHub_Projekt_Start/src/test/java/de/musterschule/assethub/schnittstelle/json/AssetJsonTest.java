package de.musterschule.assethub.schnittstelle.json;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;

import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.model.Mitarbeiter;
import de.musterschule.assethub.model.Monitor;

/**
 * Woche 7, Teil D: JSON-Darstellung eines Assets.
 */
class AssetJsonTest {

    private static final String DRUCKER =
            "DRUCKER;DR-401;Brother MFC-L8900;2023-06-20;649.00;TN-423;true;2026-06-01";

    @Test
    void datentypenWerdenRichtigGeschrieben() {
        JsonNode json = AssetJson.alsJson(AssetFactory.ausZeile(DRUCKER));

        assertTrue(json.get("kaufpreis").isNumber(), "kaufpreis ist eine JSON-Zahl");
        assertTrue(json.get("farbdruck").isBoolean(), "farbdruck ist true/false, kein Text");
        assertTrue(json.get("kaufdatum").isTextual(), "JSON kennt keinen Datumstyp");
        assertEquals(new BigDecimal("649.00"), json.get("kaufpreis").decimalValue());
    }

    @Test
    void anfuehrungszeichenWerdenMaskiert() {
        Asset mo = AssetFactory.ausZeile("MONITOR;MO-301;\"Samsung 32\"\" Curved\";2024-11-04;389.00;32");

        String text = AssetJson.text(AssetJson.alsJson(mo));

        assertTrue(text.contains("\"Samsung 32\\\" Curved\""), text);
    }

    @Test
    void verfuegbarZeigtDenAusleihstatus() {
        Monitor mo = (Monitor) AssetFactory.ausZeile("MONITOR;MO-300;Dell P2723DE;2022-05-10;329.00;27");
        mo.ausleihenAn(new Mitarbeiter("P-017", "Mia Schulz", "Vertrieb"), 14);

        assertFalse(AssetJson.alsJson(mo).get("verfuegbar").asBoolean());
    }

    @Test
    void rundreiseErgibtDieselbeZeile() {
        Asset original = AssetFactory.ausZeile(DRUCKER);

        Asset zurueck = AssetJson.ausJson(AssetJson.lesen(AssetJson.text(AssetJson.alsJson(original))));

        assertEquals(AssetFactory.zuZeile(original), AssetFactory.zuZeile(zurueck));
    }

    @Test
    void fehlendesFeldWirdGenannt() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> AssetJson.ausJson(AssetJson.lesen("{\"typ\":\"MONITOR\",\"inventarnr\":\"MO-9\"}")));

        assertEquals("Feld 'bezeichnung' fehlt", e.getMessage());
    }

    @Test
    void kaputtesJsonWirdZurIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> AssetJson.lesen("{\"typ\": MONITOR}"));
    }
}
