package de.musterschule.assethub.exception;

/**
 * Technische Ausnahme der Persistenzschicht (unchecked), verpackt die
 * urspruengliche SQLException als Ursache.
 */
public class PersistenzException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public PersistenzException(String nachricht, Throwable ursache) {
        super(nachricht, ursache);
    }
}
