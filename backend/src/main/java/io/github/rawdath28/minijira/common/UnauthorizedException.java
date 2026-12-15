package io.github.rawdath28.minijira.common;

/**
 * Levée quand l'authentification échoue (mauvais email ou mot de passe).
 *
 * <p>Le {@link GlobalExceptionHandler} la transforme en 401 Unauthorized.</p>
 */
public class UnauthorizedException extends RuntimeException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
