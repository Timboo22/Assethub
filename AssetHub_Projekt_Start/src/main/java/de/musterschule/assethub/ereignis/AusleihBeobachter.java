package de.musterschule.assethub.ereignis;

/**
 * Observer: jede Klasse, die ueber Ausleihen und Rueckgaben informiert
 * werden will, implementiert dieses Interface. Da es nur eine abstrakte
 * Methode hat, geht auch ein Lambda-Ausdruck.
 */
@FunctionalInterface
public interface AusleihBeobachter {

    void ereignisEingetreten(AusleihEreignis ereignis);
}
