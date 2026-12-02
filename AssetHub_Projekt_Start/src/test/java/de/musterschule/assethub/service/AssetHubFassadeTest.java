package de.musterschule.assethub.service;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.musterschule.assethub.dao.InMemoryDruckerDao;
import de.musterschule.assethub.dao.InMemoryMonitorDao;
import de.musterschule.assethub.dao.fabrik.InMemoryDaoFactory;
import de.musterschule.assethub.ereignis.AusleihEreignis;
import de.musterschule.assethub.ereignis.EreignisTyp;
import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.exception.PersistenzException;
import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.model.Mitarbeiter;
import de.musterschule.assethub.testdoppel.AusfallenderNotebookDao;

/**
 * Integrationstest der Fassade (Woche 6, Schritte D4 und D5).
 *
 *  - Fake:  InMemoryDaoFactory statt MySQL (aus Woche 5)
 *  - Spy:   eine Liste als Beobachter merkt sich jedes Ereignis
 *  - Stub:  AusfallenderNotebookDao simuliert einen Datenbankausfall
 *
 * Kein Test braucht eine Datenbank oder eine db.properties.
 */
class AssetHubFassadeTest {

    private static final String NB = "NOTEBOOK;NB-200;Lenovo ThinkPad T14;2024-03-01;1199.00;16;SN-T14-200;2025-03-01";

    private AssetHubFassade hub;
    private List<AusleihEreignis> ereignisse;
    private Mitarbeiter mia;

    @BeforeEach
    void aufbauen() {
        hub = new AssetHubFassade(new InMemoryDaoFactory());   // Fake
        ereignisse = new ArrayList<>();
        hub.beobachterAnmelden(ereignisse::add);                // Spy
        hub.erfassen(NB);
        mia = new Mitarbeiter("P-017", "Mia Schulz", "Vertrieb");
    }

    @Test
    void ausleihenMeldetGenauEinEreignis() throws AssetNotFoundException {
        hub.notebookAusleihen("NB-200", mia, 14);

        assertEquals(1, ereignisse.size());
        AusleihEreignis e = ereignisse.get(0);
        assertAll("Inhalt des Ereignisses",
                () -> assertEquals(EreignisTyp.AUSGELIEHEN, e.typ()),
                () -> assertEquals("NB-200", e.geraet().getInventarnr()),
                () -> assertEquals(mia, e.mitarbeiter()),
                () -> assertEquals(Asset.STICHTAG, e.datum()));
    }

    @Test
    void ausleihenUndZurueckgebenMeldetZweiEreignisse() throws AssetNotFoundException {
        hub.notebookAusleihen("NB-200", mia, 14);
        hub.notebookZurueckgeben("NB-200");

        assertEquals(List.of(EreignisTyp.AUSGELIEHEN, EreignisTyp.ZURUECKGEGEBEN),
                ereignisse.stream().map(AusleihEreignis::typ).toList());
    }

    @Test
    void unbekannteInventarnummerWirftAssetNotFoundException() {
        AssetNotFoundException e = assertThrows(AssetNotFoundException.class,
                () -> hub.notebookAusleihen("NB-999", mia, 7));

        assertEquals("NB-999", e.getInventarnr());
        assertTrue(ereignisse.isEmpty(), "bei einem Fehler darf nichts gemeldet werden");
    }

    @Test
    void rueckgabeEinesNichtVerliehenenGeraetsIstEinFehler() {
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> hub.notebookZurueckgeben("NB-200"));

        assertEquals("Lenovo ThinkPad T14 (NB-200) ist gar nicht verliehen", e.getMessage());
    }

    @Test
    void datenbankausfallWirdWeitergereichtUndNichtGemeldet() {
        AssetHubFassade kaputt = new AssetHubFassade(new AusfallenderNotebookDao(),
                new InMemoryMonitorDao(), new InMemoryDruckerDao());     // Stub
        kaputt.beobachterAnmelden(ereignisse::add);

        PersistenzException e = assertThrows(PersistenzException.class,
                () -> kaputt.notebookAusleihen("NB-200", mia, 7));

        assertInstanceOf(SQLException.class, e.getCause());
        assertTrue(ereignisse.isEmpty());
    }
}
