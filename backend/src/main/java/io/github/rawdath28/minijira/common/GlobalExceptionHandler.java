package io.github.rawdath28.minijira.common;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Point central qui transforme les exceptions Java en réponses HTTP propres.
 *
 * <p>Sans cette classe, une exception non gérée donne une erreur 500
 * ("Internal Server Error"), ce qui est faux : un email déjà pris n'est pas
 * une panne du serveur, c'est une erreur du client.</p>
 *
 * <p>{@code @RestControllerAdvice} = "s'applique à TOUS les controllers".
 * Les controllers restent simples : ils lancent une exception, et c'est ici
 * qu'on décide du code HTTP.</p>
 *
 * <p>{@link ProblemDetail} est le format d'erreur standard (RFC 9457)
 * intégré à Spring. Exemple de JSON renvoyé :</p>
 * <pre>
 * {
 *   "type": "about:blank",
 *   "title": "Conflict",
 *   "status": 409,
 *   "detail": "Cet email est déjà utilisé",
 *   "instance": "/api/users"
 * }
 * </pre>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Ressource introuvable : 404 Not Found. */
    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotFound(NotFoundException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    /** Conflit avec les données existantes : 409 Conflict. */
    @ExceptionHandler(ConflictException.class)
    public ProblemDetail handleConflict(ConflictException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
    }

    /** Identifiants incorrects : 401 Unauthorized. */
    @ExceptionHandler(UnauthorizedException.class)
    public ProblemDetail handleUnauthorized(UnauthorizedException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
    }

    /** Connecté mais pas autorisé : 403 Forbidden. */
    @ExceptionHandler(ForbiddenException.class)
    public ProblemDetail handleForbidden(ForbiddenException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    /**
     * Corps de requête illisible : JSON mal formé, ou valeur inconnue pour un
     * enum (ex. "status": "FOO") : 400 Bad Request avec un message clair.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadable(HttpMessageNotReadableException ex) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Corps de requête invalide : JSON mal formé ou valeur inconnue");
    }

    /**
     * Données d'entrée invalides (@Valid a échoué) : 400 Bad Request.
     * On ajoute un champ "errors" qui liste chaque champ fautif, pour que le
     * front puisse afficher le message sous le bon champ du formulaire :
     * { ..., "errors": { "email": "doit être une adresse email valide" } }
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Certains champs sont invalides");

        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }
        problem.setProperty("errors", errors);
        return problem;
    }
}
