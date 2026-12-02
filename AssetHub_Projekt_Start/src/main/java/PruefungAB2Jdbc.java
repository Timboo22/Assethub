import de.musterschule.assethub.dao.DruckerDao;
import de.musterschule.assethub.dao.fabrik.DaoFactory;
import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.factory.AssetFactory;
import de.musterschule.assethub.model.Drucker;

public class PruefungAB2Jdbc {
    public static void main(String[] args) throws AssetNotFoundException {
        DaoFactory fabrik = DaoFactory.ausKonfiguration();
        DruckerDao dao = fabrik.druckerDao();
        System.out.println("DAO: " + dao.getClass().getSimpleName());
        dao.speichern((Drucker) AssetFactory.ausZeile(
                "DRUCKER;DR-400;HP LaserJet M404;2021-11-02;289.00;CF259X;false;2026-03-15"));
        System.out.println("Aus MySQL gelesen: " + dao.findeNachInventarnr("DR-400").getInventarzeile());
        System.out.println("Anzahl: " + dao.findeAlle().size());
        dao.loeschen("DR-400");
        try {
            dao.findeNachInventarnr("DR-400");
        } catch (AssetNotFoundException e) {
            System.out.println("Nach dem Loeschen: " + e.getMessage());
        }
    }
}
