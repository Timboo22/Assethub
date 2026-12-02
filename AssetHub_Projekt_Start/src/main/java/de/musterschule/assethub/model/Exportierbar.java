package de.musterschule.assethub.model;

/**
 * Vertrag fuer Objekte, die sich als CSV-Zeile darstellen lassen.
 */
public interface Exportierbar {

    String TRENNZEICHEN = ";";

    String csvKopfzeile();

    String csvDatenzeile();
}
