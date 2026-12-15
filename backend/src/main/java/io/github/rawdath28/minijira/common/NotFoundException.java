package io.github.rawdath28.minijira.common;

/**
 * Levée quand une ressource demandée n'existe pas (utilisateur, projet, ticket...).
 *
 * <p>Le {@link GlobalExceptionHandler} la transforme en réponse HTTP 404.
 * Elle est dans le package {@code common} car tous les modules s'en serviront.</p>
 *
 * <p>Elle hérite de {@link RuntimeException} (exception "non vérifiée") :
 * pas besoin d'écrire {@code throws} partout, et Spring annule
 * automatiquement la transaction en cours si elle est levée.</p>
 */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
