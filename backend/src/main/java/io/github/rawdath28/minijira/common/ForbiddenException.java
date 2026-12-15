package io.github.rawdath28.minijira.common;

/**
 * Levée quand l'utilisateur est bien connecté, mais n'a pas le droit de faire
 * cette action (ex. modifier un projet dont il n'est pas propriétaire).
 *
 * <p>401 = "je ne sais pas qui tu es". 403 = "je sais qui tu es, mais c'est non".</p>
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
