import java.util.List;

import de.musterschule.assethub.dao.InMemoryNotebookDao;
import de.musterschule.assethub.dao.NotebookDao;
import de.musterschule.assethub.dao.dekorierer.ProtokollierenderNotebookDao;
import de.musterschule.assethub.dao.dekorierer.SchreibgeschuetzterNotebookDao;
import de.musterschule.assethub.dao.fabrik.DaoFactory;
import de.musterschule.assethub.dao.fabrik.InMemoryDaoFactory;
import de.musterschule.assethub.ereignis.KonsolenProtokoll;
import de.musterschule.assethub.ereignis.LeihStatistik;
import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.model.Mitarbeiter;
import de.musterschule.assethub.model.Notebook;
import de.musterschule.assethub.service.AssetHubFassade;

/*
 * LoesungW5Demo.java - prueft die Musterloesungen der Arbeitsblaetter 1-6
 * (Lehrerexemplar, LF 11a, Woche 5).
 */
public class LoesungW5Demo {

    public static void main(String[] args) throws AssetNotFoundException {
        System.out.println("=== AB 1: Factory fuer Drucker und Server ===");
        for (String z : List.of(
                "DRUCKER;DR-400;HP LaserJet M404;2021-11-02;289.00;CF259X;false;2026-03-15",
                "SERVER;SV-500;Dell PowerEdge R650;2022-01-20;6400.00;1;2;2026-06-30")) {
            Asset a = AssetFactory.ausZeile(z);
            System.out.println(a.getClass().getSimpleName() + " -> " + a.getInventarzeile());
        }
        for (String kaputt : List.of(
                "MONITOR;MO-301;LG 27UL500;2023-01-10;249.00",
                "SERVER;SV-501;Fujitsu RX2540;2022-01-20;5100.00;zwei;2;2026-06-30")) {
            try {
                AssetFactory.ausZeile(kaputt);
            } catch (IllegalArgumentException e) {
                System.out.println("Abgefangen: " + e.getMessage());
            }
        }

        System.out.println();
        System.out.println("=== AB 2: DruckerDao als neues Familienmitglied ===");
        DaoFactory fabrik = new InMemoryDaoFactory();
        System.out.println("DruckerDao: " + fabrik.druckerDao().getClass().getSimpleName());
        AssetHubFassade hub = new AssetHubFassade(fabrik);
        hub.erfassen("DRUCKER;DR-400;HP LaserJet M404;2021-11-02;289.00;CF259X;false;2026-03-15");
        System.out.println("Drucker gespeichert: "
                + fabrik.druckerDao().findeNachInventarnr("DR-400").getInventarzeile());
        try {
            hub.erfassen("SERVER;SV-500;Dell PowerEdge R650;2022-01-20;6400.00;1;2;2026-06-30");
        } catch (UnsupportedOperationException e) {
            System.out.println("Abgefangen: " + e.getMessage());
        }

        System.out.println();
        System.out.println("=== AB 3: Schreibschutz-Dekorierer und Stapelreihenfolge ===");
        NotebookDao basis = new InMemoryNotebookDao();
        basis.speichern((Notebook) AssetFactory.ausZeile(
                "NOTEBOOK;NB-200;Lenovo ThinkPad T14;2024-03-01;1199.00;16;SN-T14-200;2025-03-01"));
        NotebookDao gast = new ProtokollierenderNotebookDao(
                new SchreibgeschuetzterNotebookDao(basis));
        System.out.println("Lesen erlaubt: " + gast.findeNachInventarnr("NB-200"));
        try {
            gast.loeschen("NB-200");
        } catch (UnsupportedOperationException e) {
            System.out.println("Abgefangen: " + e.getMessage());
        }
        System.out.println("Noch vorhanden: " + basis.findeAlle().size() + " Notebook(s)");

        System.out.println();
        System.out.println("=== AB 5: Zweiter Beobachter LeihStatistik ===");
        AssetHubFassade hub2 = new AssetHubFassade(new InMemoryDaoFactory());
        LeihStatistik statistik = new LeihStatistik();
        hub2.beobachterAnmelden(new KonsolenProtokoll());
        hub2.beobachterAnmelden(statistik);
        hub2.erfassen("NOTEBOOK;NB-200;Lenovo ThinkPad T14;2024-03-01;1199.00;16;SN-T14-200;2025-03-01");
        hub2.erfassen("MONITOR;MO-300;Dell P2723DE;2022-05-10;329.00;27");
        Mitarbeiter mia = new Mitarbeiter("P-017", "Mia Schulz", "Vertrieb");
        Mitarbeiter tom = new Mitarbeiter("P-022", "Tom Berg", "IT");
        hub2.notebookAusleihen("NB-200", mia, 14);
        hub2.notebookZurueckgeben("NB-200");
        hub2.notebookAusleihen("NB-200", tom, 30);
        hub2.monitorAusleihen("MO-300", mia, 60);
        System.out.print("Statistik:\n" + statistik.bericht());

        System.out.println();
        System.out.println("=== AB 6: Fassade - Monitor-Rueckgabe und Inventarbericht ===");
        hub2.monitorZurueckgeben("MO-300");
        hub2.erfassen("NOTEBOOK;NB-201;Dell Latitude 5440;2023-09-15;1099.00;32;SN-L54-201;2025-09-01");
        hub2.inventarbericht().forEach(System.out::println);
    }
}
