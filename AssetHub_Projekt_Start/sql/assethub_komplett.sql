-- =====================================================================
-- AssetHub - vollstaendige Datenbank (LF 11a, Stand Woche 6, gilt
-- unveraendert fuer Woche 7)
--
-- Legt Datenbank, Benutzer, alle Tabellen und den Beispielbestand an.
-- ACHTUNG: Eine vorhandene Datenbank "assethub" wird geloescht und neu
-- angelegt (Auslieferungszustand). Vorher ggf. sichern:
--     mysqldump -u root -p assethub > sicherung.sql
--
-- Ausfuehren als root:
--     Konsole:      mysql -u root -p < assethub_komplett.sql
--     Workbench:    Datei oeffnen, Blitz-Symbol (Execute all)
--
-- Danach in src/main/resources/db.properties (Kopie von
-- db.properties.example) eintragen:
--     db.benutzer=assethub
--     db.passwort=AssetHub2026!
--     assethub.speicher=jdbc
-- Das Passwort ist ein Unterrichts-Beispiel - auf echten Systemen
-- immer ein eigenes vergeben (und db.properties nie committen).
-- =====================================================================

DROP DATABASE IF EXISTS assethub;
CREATE DATABASE assethub
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

-- Eigener Benutzer mit nur den noetigen Rechten (kein root im Programm!)
CREATE USER IF NOT EXISTS 'assethub'@'localhost' IDENTIFIED BY 'AssetHub2026!';
GRANT SELECT, INSERT, UPDATE, DELETE ON assethub.* TO 'assethub'@'localhost';

USE assethub;

-- ---------------------------------------------------------------------
-- Tabellen (identisch mit sql/schema.sql). Der Restwert wird bewusst
-- NICHT gespeichert - er haengt vom Stichtag ab und wird berechnet.
-- Server haben (noch) keine Tabelle und kein DAO.
-- ---------------------------------------------------------------------

-- Woche 4: JdbcNotebookDao
CREATE TABLE notebook (
    inventarnr      VARCHAR(20)     NOT NULL PRIMARY KEY,
    bezeichnung     VARCHAR(100)    NOT NULL,
    kaufdatum       DATE            NOT NULL,
    kaufpreis       DECIMAL(10,2)   NOT NULL,
    ram_gb          INT             NOT NULL,
    seriennummer    VARCHAR(50)     NOT NULL,
    letzte_wartung  DATE            NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Woche 4, Transferaufgabe: JdbcMonitorDao
CREATE TABLE monitor (
    inventarnr      VARCHAR(20)     NOT NULL PRIMARY KEY,
    bezeichnung     VARCHAR(100)    NOT NULL,
    kaufdatum       DATE            NOT NULL,
    kaufpreis       DECIMAL(10,2)   NOT NULL,
    zoll            DECIMAL(4,1)    NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Woche 5, Arbeitsblatt 2: JdbcDruckerDao
CREATE TABLE drucker (
    inventarnr      VARCHAR(20)     NOT NULL PRIMARY KEY,
    bezeichnung     VARCHAR(100)    NOT NULL,
    kaufdatum       DATE            NOT NULL,
    kaufpreis       DECIMAL(10,2)   NOT NULL,
    toner_typ       VARCHAR(30)     NOT NULL,
    farbdruck       BOOLEAN         NOT NULL,
    letzte_wartung  DATE            NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ---------------------------------------------------------------------
-- Beispielbestand (dieselben Geraete wie daten/inventar.csv).
-- Zwei Bezeichnungen enthalten absichtlich ; bzw. " (Woche 7: CSV).
-- ---------------------------------------------------------------------
INSERT INTO notebook (inventarnr, bezeichnung, kaufdatum, kaufpreis, ram_gb, seriennummer, letzte_wartung) VALUES
    ('NB-200', 'Lenovo ThinkPad T14',        '2024-03-01', 1199.00, 16, 'SN-T14-200', '2025-03-01'),
    ('NB-201', 'Dell Latitude 5440',         '2023-09-15', 1099.00, 32, 'SN-L54-201', '2025-09-01'),
    ('NB-202', 'HP EliteBook 840; mit Dock', '2025-02-10', 1349.00, 32, 'SN-HP-202',  '2026-02-10');

INSERT INTO monitor (inventarnr, bezeichnung, kaufdatum, kaufpreis, zoll) VALUES
    ('MO-300', 'Dell P2723DE',        '2022-05-10', 329.00, 27.0),
    ('MO-301', 'Samsung 32" Curved',  '2024-11-04', 389.00, 32.0);

INSERT INTO drucker (inventarnr, bezeichnung, kaufdatum, kaufpreis, toner_typ, farbdruck, letzte_wartung) VALUES
    ('DR-400', 'HP LaserJet M404',  '2021-11-02', 289.00, 'CF259X', FALSE, '2026-03-15'),
    ('DR-401', 'Brother MFC-L8900', '2023-06-20', 649.00, 'TN-423', TRUE,  '2026-06-01');

-- Kontrolle: 3 / 2 / 2 Zeilen
SELECT 'notebook' AS tabelle, COUNT(*) AS anzahl FROM notebook
UNION ALL SELECT 'monitor', COUNT(*) FROM monitor
UNION ALL SELECT 'drucker', COUNT(*) FROM drucker;
