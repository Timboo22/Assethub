package de.musterschule.assethub.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import de.musterschule.assethub.dao.InMemoryDruckerDao;
import de.musterschule.assethub.dao.InMemoryMonitorDao;
import de.musterschule.assethub.dao.InMemoryNotebookDao;
import de.musterschule.assethub.ereignis.AusleihEreignis;
import de.musterschule.assethub.ereignis.EreignisTyp;
import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.model.Mitarbeiter;
import de.musterschule.assethub.model.Monitor;

/**
 * Musterloesung Arbeitsblatt 3: Ausleihe von Monitoren ueber die Fassade.
 * Testfaelle aus der Testfalltabelle von Arbeitsblatt 1.
 */
class MonitorAusleiheTest {

    private static final String MO = "MONITOR;MO-300;Dell P2723DE;2022-05-10;329.00;27";

    private InMemoryMonitorDao monitore;
    private AssetHubFassade hub;
    private List<AusleihEreignis> ereignisse;
    private Mitarbeiter tom;

    @BeforeEach
    void aufbauen() {
        monitore = new InMemoryMonitorDao();
        hub = new AssetHubFassade(new InMemoryNotebookDao(), monitore, new InMemoryDruckerDao());
        ereignisse = new ArrayList<>();
        hub.beobachterAnmelden(ereignisse::add);
        hub.erfassen(MO);
        tom = new Mitarbeiter("P-022", "Tom Berg", "IT");
    }

    // TF 1, 2, 3: gueltige Klasse, untere Grenze, Repraesentant, obere Grenze
    @ParameterizedTest(name = "TF {0} Tage: gueltig")
    @ValueSource(ints = {1, 30, 90})
    void verfuegbarerMonitorWirdVerliehen(int tage) throws AssetNotFoundException {
        hub.monitorAusleihen("MO-300", tom, tage);

        Monitor m = monitore.findeNachInventarnr("MO-300");
        assertEquals(Optional.of(tom), m.aktuellerNutzer());
        assertEquals(EreignisTyp.AUSGELIEHEN, ereignisse.get(0).typ());
    }

    // TF 4, 5: ungueltige Klassen, jeweils direkt an der Grenze
    @ParameterizedTest(name = "TF {0} Tage: ungueltig")
    @ValueSource(ints = {0, 91})
    void leihdauerAusserhalbDerGrenzenWirdAbgelehnt(int tage) throws AssetNotFoundException {
        assertThrows(IllegalArgumentException.class,
                () -> hub.monitorAusleihen("MO-300", tom, tage));

        assertTrue(monitore.findeNachInventarnr("MO-300").istVerfuegbar());
        assertTrue(ereignisse.isEmpty());
    }

    // TF 6: Geraet bereits verliehen
    @Test
    void bereitsVerliehenerMonitorWirdAbgelehnt() throws AssetNotFoundException {
        hub.monitorAusleihen("MO-300", tom, 7);
        Mitarbeiter mia = new Mitarbeiter("P-017", "Mia Schulz", "Vertrieb");

        assertThrows(IllegalStateException.class, () -> hub.monitorAusleihen("MO-300", mia, 7));
        assertEquals(1, ereignisse.size());
    }

    // TF 7: Geraet existiert nicht
    @Test
    void unbekannterMonitorWirdAbgelehnt() {
        assertThrows(AssetNotFoundException.class, () -> hub.monitorAusleihen("MO-999", tom, 7));
    }

    // TF 8: Mitarbeiter fehlt - dieser Test hat den Fehler gefunden
    @Test
    void ausleiheOhneMitarbeiterWirdAbgelehnt() throws AssetNotFoundException {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> hub.monitorAusleihen("MO-300", null, 7));

        assertEquals("Ausleihe ohne Mitarbeiter ist nicht erlaubt", e.getMessage());
        assertTrue(monitore.findeNachInventarnr("MO-300").istVerfuegbar());
        assertTrue(ereignisse.isEmpty());
    }

    // TF 9: Rueckgabe macht den Monitor wieder verfuegbar
    @Test
    void rueckgabeMachtMonitorWiederVerfuegbar() throws AssetNotFoundException {
        hub.monitorAusleihen("MO-300", tom, 7);
        hub.monitorZurueckgeben("MO-300");

        assertTrue(monitore.findeNachInventarnr("MO-300").istVerfuegbar());
        assertEquals(EreignisTyp.ZURUECKGEGEBEN, ereignisse.get(1).typ());
        assertEquals(tom, ereignisse.get(1).mitarbeiter());
    }
}
