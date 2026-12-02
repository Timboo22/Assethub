package de.musterschule.assethub.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.exception.PersistenzException;
import de.musterschule.assethub.model.Notebook;

/**
 * JDBC-Implementierung von NotebookDao gegen MySQL (Woche 4).
 */
public class JdbcNotebookDao implements NotebookDao {

    private static final Logger LOG = Logger.getLogger(JdbcNotebookDao.class.getName());

    private final String url;
    private final String benutzer;
    private final String passwort;

    public JdbcNotebookDao(String url, String benutzer, String passwort) {
        this.url = url;
        this.benutzer = benutzer;
        this.passwort = passwort;
    }

    private Connection verbinden() throws SQLException {
        return DriverManager.getConnection(url, benutzer, passwort);
    }

    @Override
    public void speichern(Notebook notebook) {
        String sql = """
                INSERT INTO notebook
                    (inventarnr, bezeichnung, kaufdatum, kaufpreis,
                     ram_gb, seriennummer, letzte_wartung)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    bezeichnung = VALUES(bezeichnung),
                    kaufdatum = VALUES(kaufdatum),
                    kaufpreis = VALUES(kaufpreis),
                    ram_gb = VALUES(ram_gb),
                    seriennummer = VALUES(seriennummer),
                    letzte_wartung = VALUES(letzte_wartung)
                """;
        try (Connection con = verbinden();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, notebook.getInventarnr());
            ps.setString(2, notebook.getBezeichnung());
            ps.setDate(3, java.sql.Date.valueOf(notebook.getKaufdatum()));
            ps.setBigDecimal(4, notebook.getKaufpreis());
            ps.setInt(5, notebook.getRamGb());
            ps.setString(6, notebook.getSeriennummer());
            ps.setDate(7, java.sql.Date.valueOf(notebook.letzteWartung()));
            ps.executeUpdate();

            LOG.log(Level.INFO, "Notebook {0} gespeichert.", notebook.getInventarnr());

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Speichern von " + notebook.getInventarnr()
                    + " fehlgeschlagen.", e);
            throw new PersistenzException(
                    "Notebook " + notebook.getInventarnr()
                    + " konnte nicht gespeichert werden.", e);
        }
    }

    @Override
    public Notebook findeNachInventarnr(String inventarnr) throws AssetNotFoundException {
        String sql = "SELECT * FROM notebook WHERE inventarnr = ?";
        try (Connection con = verbinden();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, inventarnr);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new AssetNotFoundException(inventarnr);
                }
                return zeileZuNotebook(rs);
            }

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lesen von " + inventarnr + " fehlgeschlagen.", e);
            throw new PersistenzException(
                    "Notebook " + inventarnr + " konnte nicht gelesen werden.", e);
        }
    }

    @Override
    public List<Notebook> findeAlle() {
        String sql = "SELECT * FROM notebook ORDER BY inventarnr";
        List<Notebook> ergebnis = new ArrayList<>();
        try (Connection con = verbinden();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ergebnis.add(zeileZuNotebook(rs));
            }
            return ergebnis;

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lesen aller Notebooks fehlgeschlagen.", e);
            throw new PersistenzException(
                    "Notebook-Liste konnte nicht gelesen werden.", e);
        }
    }

    @Override
    public void loeschen(String inventarnr) throws AssetNotFoundException {
        String sql = "DELETE FROM notebook WHERE inventarnr = ?";
        try (Connection con = verbinden();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, inventarnr);
            int anzahl = ps.executeUpdate();
            if (anzahl == 0) {
                throw new AssetNotFoundException(inventarnr);
            }
            LOG.log(Level.INFO, "Notebook {0} geloescht.", inventarnr);

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Loeschen von " + inventarnr + " fehlgeschlagen.", e);
            throw new PersistenzException(
                    "Notebook " + inventarnr + " konnte nicht geloescht werden.", e);
        }
    }

    private Notebook zeileZuNotebook(ResultSet rs) throws SQLException {
        LocalDate letzteWartung = rs.getDate("letzte_wartung").toLocalDate();
        return new Notebook(
                rs.getString("inventarnr"),
                rs.getString("bezeichnung"),
                rs.getDate("kaufdatum").toLocalDate(),
                rs.getBigDecimal("kaufpreis"),
                rs.getInt("ram_gb"),
                rs.getString("seriennummer"),
                letzteWartung);
    }
}
