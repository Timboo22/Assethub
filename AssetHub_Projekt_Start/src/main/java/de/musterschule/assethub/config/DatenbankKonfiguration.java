package de.musterschule.assethub.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Singleton (Einzelstueck): haelt die Verbindungs- und Speicher-
 * einstellungen von AssetHub genau einmal im Speicher.
 *
 * Gelesen wird die Datei db.properties aus dem Klassenpfad (in Maven:
 * src/main/resources/db.properties). Fehlt sie, gelten Standardwerte.
 * Die Datei gehoert NICHT ins Git-Repository (Passwort!) - eingecheckt
 * wird nur db.properties.example (siehe Git-Unterlagen Woche 1).
 */
public final class DatenbankKonfiguration {

    private static DatenbankKonfiguration instanz;

    private final String url;
    private final String benutzer;
    private final String passwort;
    private final String speicherart;
    private final boolean protokollAktiv;
    private final String quelle;

    // (1) privater Konstruktor - "new DatenbankKonfiguration()" ist
    //     ausserhalb dieser Klasse ein Compilerfehler
    private DatenbankKonfiguration() {
        Properties p = new Properties();
        String gelesenAus = "Standardwerte";
        try (InputStream in = DatenbankKonfiguration.class
                .getResourceAsStream("/db.properties")) {
            if (in != null) {
                p.load(in);
                gelesenAus = "db.properties";
            }
        } catch (IOException e) {
            gelesenAus = "Standardwerte (db.properties nicht lesbar)";
        }
        this.url = p.getProperty("db.url",
                "jdbc:mysql://localhost:3306/assethub?useSSL=false&serverTimezone=UTC");
        this.benutzer = p.getProperty("db.benutzer", "assethub");
        this.passwort = p.getProperty("db.passwort", "");
        this.speicherart = p.getProperty("assethub.speicher", "inmemory");
        this.protokollAktiv = Boolean.parseBoolean(
                p.getProperty("assethub.protokoll", "false"));
        this.quelle = gelesenAus;
    }

    // (2) einziger Zugang; synchronized, damit auch zwei gleichzeitig
    //     startende Threads nicht zwei Instanzen erzeugen
    public static synchronized DatenbankKonfiguration getInstanz() {
        if (instanz == null) {
            instanz = new DatenbankKonfiguration();
        }
        return instanz;
    }

    public String getUrl() {
        return url;
    }

    public String getBenutzer() {
        return benutzer;
    }

    public String getPasswort() {
        return passwort;
    }

    /** "jdbc" oder "inmemory" - entscheidet ueber die DAO-Familie. */
    public String getSpeicherart() {
        return speicherart;
    }

    /** true, wenn DAO-Aufrufe protokolliert werden sollen. */
    public boolean isProtokollAktiv() {
        return protokollAktiv;
    }

    public String getQuelle() {
        return quelle;
    }
}
