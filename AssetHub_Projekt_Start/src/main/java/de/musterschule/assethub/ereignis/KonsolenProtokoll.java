package de.musterschule.assethub.ereignis;

/**
 * Konkreter Beobachter 1: schreibt jedes Ereignis auf die Konsole.
 */
public class KonsolenProtokoll implements AusleihBeobachter {

    @Override
    public void ereignisEingetreten(AusleihEreignis e) {
        System.out.println("  [Ausleihprotokoll] " + e.datum() + " " + e.typ() + ": "
                + e.geraet().getInventarnr() + " / " + e.mitarbeiter().getName());
    }
}
