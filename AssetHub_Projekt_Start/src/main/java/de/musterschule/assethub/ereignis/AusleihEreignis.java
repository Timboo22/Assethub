package de.musterschule.assethub.ereignis;

import java.time.LocalDate;

import de.musterschule.assethub.model.Asset;
import de.musterschule.assethub.model.Mitarbeiter;

/**
 * Unveraenderliche Nachricht "was ist passiert?" - wird an alle
 * angemeldeten Beobachter verteilt.
 */
public record AusleihEreignis(EreignisTyp typ, Asset geraet,
                              Mitarbeiter mitarbeiter, LocalDate datum) {
}
