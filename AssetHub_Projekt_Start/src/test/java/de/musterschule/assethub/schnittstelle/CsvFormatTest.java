package de.musterschule.assethub.schnittstelle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Woche 7, Teil D: CsvFormat - Aequivalenzklassen wie in Woche 6:
 * Feld ohne Sonderzeichen / mit ; / mit " / mit beidem.
 */
class CsvFormatTest {

    @ParameterizedTest(name = "[{0}] -> [{1}]")
    @CsvSource(delimiter = '|', quoteCharacter = '\'', value = {
        "Dell P2723DE            | Dell P2723DE",
        "HP EliteBook; mit Dock  | \"HP EliteBook; mit Dock\"",
        "Samsung 32\" Curved     | \"Samsung 32\"\" Curved\"",
        "A;\"B\"                 | \"A;\"\"B\"\"\"",
        "''                      | ''"
    })
    void maskierenNurWennNoetig(String feld, String erwartet) {
        assertEquals(erwartet, CsvFormat.maskieren(feld));
    }

    @Test
    void zerlegenErkenntSemikolonImFeld() {
        assertEquals(List.of("NOTEBOOK", "NB-202", "HP EliteBook 840; mit Dock", "2025-02-10"),
                CsvFormat.zerlegen("NOTEBOOK;NB-202;\"HP EliteBook 840; mit Dock\";2025-02-10"));
    }

    @Test
    void zerlegenWandeltDoppeltesAnfuehrungszeichenZurueck() {
        assertEquals(List.of("MO-301", "Samsung 32\" Curved", "32"),
                CsvFormat.zerlegen("MO-301;\"Samsung 32\"\" Curved\";32"));
    }

    @Test
    void leereFelderBleibenErhalten() {
        assertEquals(List.of("a", "", "", "b", ""), CsvFormat.zerlegen("a;;;b;"));
    }

    @Test
    void verbindenUndZerlegenSindUmkehrbar() {
        List<String> felder = List.of("x;y", "27\"", "", "\"\"", "normal");
        assertEquals(felder, CsvFormat.zerlegen(CsvFormat.verbinden(felder)));
    }

    @Test
    void offenesAnfuehrungszeichenIstEinFehler() {
        assertThrows(IllegalArgumentException.class,
                () -> CsvFormat.zerlegen("MO-311;\"LG 24\"\" Office;179.00"));
    }
}
