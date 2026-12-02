package de.musterschule.assethub.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import de.musterschule.assethub.dao.fabrik.InMemoryDaoFactory;

/**
 * Musterloesung Arbeitsblatt 5 (Erweiterung): Inventarbericht der Fassade.
 */
class InventarberichtTest {

    @Test
    void berichtIstNachInventarnummerSortiertUndSummiert() {
        AssetHubFassade hub = new AssetHubFassade(new InMemoryDaoFactory());
        hub.erfassen("MONITOR;MO-300;Dell P2723DE;2022-05-10;329.00;27");
        hub.erfassen("NOTEBOOK;NB-201;Dell Latitude 5440;2023-09-15;1099.00;32;SN-L54-201;2025-09-01");
        hub.erfassen("NOTEBOOK;NB-200;Lenovo ThinkPad T14;2024-03-01;1199.00;16;SN-T14-200;2025-03-01");

        assertEquals(List.of(
                "Monitor MO-300, 27 Zoll, Restwert 49,35 EUR",
                "Notebook NB-200, 16 GB RAM, Restwert 199,83 EUR",
                "Notebook NB-201, 32 GB RAM, Restwert 30,53 EUR",
                "Summe Restwerte: 279,71 EUR"), hub.inventarbericht());
    }

    @Test
    void leererBestandErgibtNurDieSummenzeile() {
        AssetHubFassade hub = new AssetHubFassade(new InMemoryDaoFactory());

        assertEquals(List.of("Summe Restwerte: 0,00 EUR"), hub.inventarbericht());
    }
}
