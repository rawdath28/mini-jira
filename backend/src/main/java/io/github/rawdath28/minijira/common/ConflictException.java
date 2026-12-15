package io.github.rawdath28.minijira.common;

/**
 * Levée quand une action entre en conflit avec l'état actuel des données :
 * email déjà utilisé, clé de projet déjà prise, transition de ticket interdite...
 *
 * <p>Le {@link GlobalExceptionHandler} la transforme en réponse HTTP 409 Conflict.</p>
 */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
