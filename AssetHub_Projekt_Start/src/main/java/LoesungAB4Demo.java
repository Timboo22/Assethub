import de.musterschule.assethub.config.DatenbankKonfiguration;
import de.musterschule.assethub.service.AssetHubFassade;

/*
 * LoesungAB4Demo.java - Musterloesung Arbeitsblatt 4 (Lehrerexemplar).
 * Erwartet im Klassenpfad eine db.properties mit assethub.protokoll=true.
 */
public class LoesungAB4Demo {
    public static void main(String[] args) {
        DatenbankKonfiguration k = DatenbankKonfiguration.getInstanz();
        System.out.println("Quelle: " + k.getQuelle() + ", Protokoll aktiv: " + k.isProtokollAktiv());
        AssetHubFassade hub = AssetHubFassade.ausKonfiguration();
        hub.erfassen("NOTEBOOK;NB-200;Lenovo ThinkPad T14;2024-03-01;1199.00;16;SN-T14-200;2025-03-01");
        hub.erfassen("MONITOR;MO-300;Dell P2723DE;2022-05-10;329.00;27");
        System.out.println("Notebooks: " + hub.alleNotebooks().size());
    }
}
