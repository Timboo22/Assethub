package de.musterschule.assethub.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import de.musterschule.assethub.exception.AssetNotFoundException;
import de.musterschule.assethub.exception.PersistenzException;
import de.musterschule.assethub.model.Monitor;

/**
 * JDBC-Implementierung von MonitorDao (Musterloesung der
 * Transferaufgabe aus Woche 4).
 */
public class JdbcMonitorDao implements MonitorDao {

    private static final Logger LOG = Logger.getLogger(JdbcMonitorDao.class.getName());

    private final String url;
    private final String benutzer;
    private final String passwort;

    public JdbcMonitorDao(String url, String benutzer, String passwort) {
        this.url = url;
        this.benutzer = benutzer;
        this.passwort = passwort;
    }

    private Connection verbinden() throws SQLException {
        return DriverManager.getConnection(url, benutzer, passwort);
    }

    @Override
    public void speichern(Monitor monitor) {
        String sql = """
                INSERT INTO monitor
                    (inventarnr, bezeichnung, kaufdatum, kaufpreis, zoll)
                VALUES (?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    bezeichnung = VALUES(bezeichnung),
                    kaufdatum = VALUES(kaufdatum),
                    kaufpreis = VALUES(kaufpreis),
                    zoll = VALUES(zoll)
                """;
        try (Connection con = verbinden();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, monitor.getInventarnr());
            ps.setString(2, monitor.getBezeichnung());
            ps.setDate(3, java.sql.Date.valueOf(monitor.getKaufdatum()));
            ps.setBigDecimal(4, monitor.getKaufpreis());
            ps.setBigDecimal(5, monitor.getZoll());
            ps.executeUpdate();

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Speichern von " + monitor.getInventarnr()
                    + " fehlgeschlagen.", e);
            throw new PersistenzException(
                    "Monitor " + monitor.getInventarnr()
                    + " konnte nicht gespeichert werden.", e);
        }
    }

    @Override
    public Monitor findeNachInventarnr(String inventarnr) throws AssetNotFoundException {
        String sql = "SELECT * FROM monitor WHERE inventarnr = ?";
        try (Connection con = verbinden();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, inventarnr);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new AssetNotFoundException(inventarnr);
                }
                return zeileZuMonitor(rs);
            }

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lesen von " + inventarnr + " fehlgeschlagen.", e);
            throw new PersistenzException(
                    "Monitor " + inventarnr + " konnte nicht gelesen werden.", e);
        }
    }

    @Override
    public List<Monitor> findeAlle() {
        String sql = "SELECT * FROM monitor ORDER BY inventarnr";
        List<Monitor> ergebnis = new ArrayList<>();
        try (Connection con = verbinden();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ergebnis.add(zeileZuMonitor(rs));
            }
            return ergebnis;

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lesen aller Monitore fehlgeschlagen.", e);
            throw new PersistenzException(
                    "Monitor-Liste konnte nicht gelesen werden.", e);
        }
    }

    @Override
    public void loeschen(String inventarnr) throws AssetNotFoundException {
        String sql = "DELETE FROM monitor WHERE inventarnr = ?";
        try (Connection con = verbinden();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, inventarnr);
            if (ps.executeUpdate() == 0) {
                throw new AssetNotFoundException(inventarnr);
            }

        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Loeschen von " + inventarnr + " fehlgeschlagen.", e);
            throw new PersistenzException(
                    "Monitor " + inventarnr + " konnte nicht geloescht werden.", e);
        }
    }

    private Monitor zeileZuMonitor(ResultSet rs) throws SQLException {
        return new Monitor(
                rs.getString("inventarnr"),
                rs.getString("bezeichnung"),
                rs.getDate("kaufdatum").toLocalDate(),
                rs.getBigDecimal("kaufpreis"),
                rs.getBigDecimal("zoll"));
    }
}
