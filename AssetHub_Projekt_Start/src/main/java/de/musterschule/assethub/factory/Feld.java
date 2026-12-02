package de.musterschule.assethub.factory;

/**
 * Woche 7: Name und Datentyp eines Feldes im Austauschformat.
 * Der Name ist zugleich XML-Elementname und JSON-Schluessel.
 */
public record Feld(String name, Feldart art) {
}
