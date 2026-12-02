-- AssetHub - Schema Stand Woche 5 (notebook aus Woche 4, monitor aus
-- der Transferaufgabe Woche 4). Restwert wird bewusst nicht gespeichert.

CREATE TABLE IF NOT EXISTS notebook (
    inventarnr      VARCHAR(20)     NOT NULL PRIMARY KEY,
    bezeichnung     VARCHAR(100)    NOT NULL,
    kaufdatum       DATE            NOT NULL,
    kaufpreis       DECIMAL(10,2)   NOT NULL,
    ram_gb          INT             NOT NULL,
    seriennummer    VARCHAR(50)     NOT NULL,
    letzte_wartung  DATE            NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS monitor (
    inventarnr      VARCHAR(20)     NOT NULL PRIMARY KEY,
    bezeichnung     VARCHAR(100)    NOT NULL,
    kaufdatum       DATE            NOT NULL,
    kaufpreis       DECIMAL(10,2)   NOT NULL,
    zoll            DECIMAL(4,1)    NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Nur fuer Arbeitsblatt 2 (Zusatzaufgabe JdbcDruckerDao)
CREATE TABLE IF NOT EXISTS drucker (
    inventarnr      VARCHAR(20)     NOT NULL PRIMARY KEY,
    bezeichnung     VARCHAR(100)    NOT NULL,
    kaufdatum       DATE            NOT NULL,
    kaufpreis       DECIMAL(10,2)   NOT NULL,
    toner_typ       VARCHAR(30)     NOT NULL,
    farbdruck       BOOLEAN         NOT NULL,
    letzte_wartung  DATE            NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
