package de.musterschule.assethub.ereignis;

import java.util.ArrayList;
import java.util.List;

/**
 * Subject (Beobachtetes): verwaltet die Liste der Beobachter und
 * verteilt jedes Ereignis an alle. Kennt die Beobachter nur ueber das
 * Interface AusleihBeobachter - nie ueber ihre konkrete Klasse.
 */
public class EreignisVerteiler {

    private final List<AusleihBeobachter> beobachter = new ArrayList<>();

    public void anmelden(AusleihBeobachter b) {
        beobachter.add(b);
    }

    public void abmelden(AusleihBeobachter b) {
        beobachter.remove(b);
    }

    public void melden(AusleihEreignis ereignis) {
        for (AusleihBeobachter b : List.copyOf(beobachter)) {
            b.ereignisEingetreten(ereignis);
        }
    }
}
