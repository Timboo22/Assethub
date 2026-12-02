package de.musterschule.assethub.exception;

/**
 * Fachliche Ausnahme: das angefragte Asset existiert nicht (checked).
 */
public class AssetNotFoundException extends Exception {

    private static final long serialVersionUID = 1L;

    private final String inventarnr;

    public AssetNotFoundException(String inventarnr) {
        super("Kein Asset mit Inventarnummer '" + inventarnr + "' gefunden.");
        this.inventarnr = inventarnr;
    }

    public String getInventarnr() {
        return inventarnr;
    }
}
