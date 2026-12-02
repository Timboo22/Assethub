import java.util.List;

import de.musterschule.assethub.config.DatenbankKonfiguration;
import de.musterschule.assethub.dao.NotebookDao;
import de.musterschule.assethub.dao.dekorierer.ProtokollierenderNotebookDao;
import de.musterschule.assethub.dao.fabrik.DaoFactory;
import de.musterschule.assethub.ereignis.KonsolenProtokoll;
import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.model.Mitarbeiter;
import de.musterschule.assethub.model.Notebook;
import de.musterschule.assethub.service.AssetHubFassade;

/*
 * AssetHubW5Demo.java - Entwurfsmuster in AssetHub (LF 11a, Woche 5, Teil D)
 *
 * Laeuft ohne Datenbank (Standard: assethub.speicher=inmemory). Mit
 * einer db.properties im Klassenpfad und assethub.speicher=jdbc laeuft
 * dasselbe Programm unveraendert gegen MySQL.
 */
public class AssetHubW5Demo {

    static final String NB1 = "NOTEBOOK;NB-200;Lenovo ThinkPad T14;2024-03-01;1199.00;16;SN-T14-200;2025-03-01";
    static final String NB2 = "NOTEBOOK;NB-201;Dell Latitude 5440;2023-09-15;1099.00;32;SN-L54-201;2025-09-01";
    static final String MO1 = "MONITOR;MO-300;Dell P2723DE;2022-05-10;329.00;27";

    public static void main(String[] args) throws AssetNotFoundException {
        System.out.println("=== Schritt 1: Singleton - DatenbankKonfiguration ===");
        DatenbankKonfiguration k1 = DatenbankKonfiguration.getInstanz();
        DatenbankKonfiguration k2 = DatenbankKonfiguration.getInstanz();
        System.out.println("k1 == k2 ? " + (k1 == k2));
        System.out.println("Quelle: " + k1.getQuelle() + ", Speicherart: " + k1.getSpeicherart());

        System.out.println();
        System.out.println("=== Schritt 2: Factory - Assets aus Textzeilen ===");
        for (String zeile : List.of(NB1, MO1)) {
            Asset a = AssetFactory.ausZeile(zeile);
            System.out.println(a.getClass().getSimpleName() + " -> " + a.getInventarzeile());
        }
        try {
            AssetFactory.ausZeile("BEAMER;BE-1;Epson;2024-01-01;600.00");
        } catch (IllegalArgumentException e) {
            System.out.println("Abgefangen: " + e.getMessage());
        }

        System.out.println();
        System.out.println("=== Schritt 3: Abstract Factory - DAO-Familie aus der Konfiguration ===");
        DaoFactory fabrik = DaoFactory.ausKonfiguration();
        System.out.println("Fabrik:      " + fabrik.getClass().getSimpleName());
        System.out.println("NotebookDao: " + fabrik.notebookDao().getClass().getSimpleName());
        System.out.println("MonitorDao:  " + fabrik.monitorDao().getClass().getSimpleName());

        System.out.println();
        System.out.println("=== Schritt 4: Decorator - NotebookDao mit Protokoll ===");
        NotebookDao dao = new ProtokollierenderNotebookDao(fabrik.notebookDao());
        dao.speichern((Notebook) AssetFactory.ausZeile(NB1));
        dao.speichern((Notebook) AssetFactory.ausZeile(NB2));
        System.out.println("Gefunden: " + dao.findeNachInventarnr("NB-200").getInventarzeile());
        dao.findeAlle();
        dao.loeschen("NB-200");
        dao.loeschen("NB-201");

        System.out.println();
        System.out.println("=== Schritt 5 + 6: Observer und Facade ===");
        AssetHubFassade hub = new AssetHubFassade(fabrik);
        hub.beobachterAnmelden(new KonsolenProtokoll());
        hub.beobachterAnmelden(e -> System.out.println("  [Lambda-Beobachter] " + e.typ()));

        hub.erfassen(NB1);
        hub.erfassen(MO1);
        Mitarbeiter mia = new Mitarbeiter("P-017", "Mia Schulz", "Vertrieb");
        hub.notebookAusleihen("NB-200", mia, 14);
        try {
            hub.notebookAusleihen("NB-200", new Mitarbeiter("P-022", "Tom Berg", "IT"), 7);
        } catch (IllegalStateException e) {
            System.out.println("Abgefangen: " + e.getMessage());
        }
        hub.notebookZurueckgeben("NB-200");
        System.out.println("Notebooks im Bestand: " + hub.alleNotebooks().size());
    }
}
