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
import de.musterschule.assethub.model.Drucker;

/**
 * JDBC-Implementierung von DruckerDao (Musterloesung Zusatz AB 2).
 */
public class JdbcDruckerDao implements DruckerDao {

    private static final Logger LOG = Logger.getLogger(JdbcDruckerDao.class.getName());

    private final String url;
    private final String benutzer;
    private final String passwort;

    public JdbcDruckerDao(String url, String benutzer, String passwort) {
        this.url = url;
        this.benutzer = benutzer;
        this.passwort = passwort;
    }

    private Connection verbinden() throws SQLException {
        return DriverManager.getConnection(url, benutzer, passwort);
    }

    @Override
    public void speichern(Drucker d) {
        String sql = """
                INSERT INTO drucker
                    (inventarnr, bezeichnung, kaufdatum, kaufpreis,
                     toner_typ, farbdruck, letzte_wartung)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    bezeichnung = VALUES(bezeichnung),
                    kaufdatum = VALUES(kaufdatum),
                    kaufpreis = VALUES(kaufpreis),
                    toner_typ = VALUES(toner_typ),
                    farbdruck = VALUES(farbdruck),
                    letzte_wartung = VALUES(letzte_wartung)
                """;
        try (Connection con = verbinden();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, d.getInventarnr());
            ps.setString(2, d.getBezeichnung());
            ps.setDate(3, java.sql.Date.valueOf(d.getKaufdatum()));
            ps.setBigDecimal(4, d.getKaufpreis());
            ps.setString(5, d.getTonerTyp());
            ps.setBoolean(6, d.isFarbdruck());
            ps.setDate(7, java.sql.Date.valueOf(d.letzteWartung()));
            ps.executeUpdate();
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Speichern von " + d.getInventarnr() + " fehlgeschlagen.", e);
            throw new PersistenzException(
                    "Drucker " + d.getInventarnr() + " konnte nicht gespeichert werden.", e);
        }
    }

    @Override
    public Drucker findeNachInventarnr(String inventarnr) throws AssetNotFoundException {
        String sql = "SELECT * FROM drucker WHERE inventarnr = ?";
        try (Connection con = verbinden();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, inventarnr);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new AssetNotFoundException(inventarnr);
                }
                return zeileZuDrucker(rs);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lesen von " + inventarnr + " fehlgeschlagen.", e);
            throw new PersistenzException(
                    "Drucker " + inventarnr + " konnte nicht gelesen werden.", e);
        }
    }

    @Override
    public List<Drucker> findeAlle() {
        String sql = "SELECT * FROM drucker ORDER BY inventarnr";
        List<Drucker> ergebnis = new ArrayList<>();
        try (Connection con = verbinden();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ergebnis.add(zeileZuDrucker(rs));
            }
            return ergebnis;
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lesen aller Drucker fehlgeschlagen.", e);
            throw new PersistenzException("Drucker-Liste konnte nicht gelesen werden.", e);
        }
    }

    @Override
    public void loeschen(String inventarnr) throws AssetNotFoundException {
        String sql = "DELETE FROM drucker WHERE inventarnr = ?";
        try (Connection con = verbinden();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, inventarnr);
            if (ps.executeUpdate() == 0) {
                throw new AssetNotFoundException(inventarnr);
            }
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Loeschen von " + inventarnr + " fehlgeschlagen.", e);
            throw new PersistenzException(
                    "Drucker " + inventarnr + " konnte nicht geloescht werden.", e);
        }
    }

    private Drucker zeileZuDrucker(ResultSet rs) throws SQLException {
        return new Drucker(
                rs.getString("inventarnr"),
                rs.getString("bezeichnung"),
                rs.getDate("kaufdatum").toLocalDate(),
                rs.getBigDecimal("kaufpreis"),
                rs.getString("toner_typ"),
                rs.getBoolean("farbdruck"),
                rs.getDate("letzte_wartung").toLocalDate());
    }
}
