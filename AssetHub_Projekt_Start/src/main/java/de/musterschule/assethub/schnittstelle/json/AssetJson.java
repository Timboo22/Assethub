package de.musterschule.assethub.schnittstelle.json;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;

import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.factory.AssetTyp;
import de.musterschule.assethub.factory.Feld;
import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.model.Ausleihbar;

/**
 * Woche 7: wandelt Assets in JSON um und zurueck (Bibliothek Jackson).
 *
 * Jackson kuemmert sich um Anfuehrungszeichen, Backslashes und
 * Umlaute - JSON wird NIE von Hand mit + zusammengesetzt.
 *
 * Die Feldnamen kommen aus AssetTyp.felder(); die Feldart entscheidet,
 * ob ein Wert als JSON-Text, -Zahl oder -Wahrheitswert geschrieben wird.
 */
public final class AssetJson {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            // 1199.10 als BigDecimal lesen, nicht als double (Rundungsfehler!)
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            // 649.00 bleibt 649.00 (Jackson entfernt sonst die Nachkommanullen)
            .setNodeFactory(JsonNodeFactory.withExactBigDecimals(true));

    private AssetJson() {
        // reine Hilfsklasse - keine Objekte
    }

    /** Ein Asset als JSON-Objekt. restwert und verfuegbar sind berechnet. */
    public static ObjectNode alsJson(Asset a) {
        AssetTyp typ = AssetFactory.typVon(a);
        List<Feld> felder = typ.felder();
        List<String> werte = AssetFactory.werteVon(a);

        ObjectNode knoten = MAPPER.createObjectNode();
        knoten.put("typ", typ.name());
        for (int i = 0; i < felder.size(); i++) {
            Feld f = felder.get(i);
            String wert = werte.get(i);
            switch (f.art()) {
                case ZAHL -> knoten.put(f.name(), new BigDecimal(wert));
                case WAHRHEITSWERT -> knoten.put(f.name(), Boolean.parseBoolean(wert));
                case TEXT, DATUM -> knoten.put(f.name(), wert);
            }
        }
        knoten.put("restwert", a.berechneRestwert());
        if (a instanceof Ausleihbar ausleihbar) {
            knoten.put("verfuegbar", ausleihbar.istVerfuegbar());
        }
        return knoten;
    }

    /** Eine Liste von Assets als JSON-Array. */
    public static ArrayNode alsJson(List<Asset> assets) {
        ArrayNode liste = MAPPER.createArrayNode();
        for (Asset a : assets) {
            liste.add(alsJson(a));
        }
        return liste;
    }

    /**
     * Erzeugt ein Asset aus einem JSON-Objekt. Fehlt ein Feld oder ist
     * ein Wert ungueltig, gibt es eine IllegalArgumentException mit
     * verstaendlicher Meldung. restwert/verfuegbar werden ignoriert.
     */
    public static Asset ausJson(JsonNode knoten) {
        if (knoten == null || !knoten.isObject()) {
            throw new IllegalArgumentException("JSON-Objekt { ... } erwartet");
        }
        AssetTyp typ = AssetFactory.typAus(pflichtwert(knoten, "typ"));
        List<String> werte = new ArrayList<>();
        for (Feld f : typ.felder()) {
            werte.add(pflichtwert(knoten, f.name()));
        }
        return AssetFactory.ausWerten(typ, werte);
    }

    /** Liest JSON-Text; ungueltiges JSON wird zur IllegalArgumentException. */
    public static JsonNode lesen(String text) {
        try {
            return MAPPER.readTree(text);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Kein gueltiges JSON: " + e.getOriginalMessage(), e);
        }
    }

    /** JSON-Knoten als eingerueckter Text (gut lesbar). */
    public static String text(JsonNode knoten) {
        try {
            return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(knoten);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);   // kann bei JsonNode nicht auftreten
        }
    }

    /** Neues, leeres JSON-Objekt (z.B. fuer Fehlermeldungen). */
    public static ObjectNode objekt() {
        return MAPPER.createObjectNode();
    }

    /** Liest einen Pflichtwert als Text; fehlt er, gibt es eine IllegalArgumentException. */
    public static String pflichtwert(JsonNode knoten, String name) {
        JsonNode wert = knoten.get(name);
        if (wert == null || wert.isNull()) {
            throw new IllegalArgumentException("Feld '" + name + "' fehlt");
        }
        if (!wert.isValueNode()) {
            throw new IllegalArgumentException("Feld '" + name + "' muss ein einfacher Wert sein");
        }
        return wert.asText();
    }
}
