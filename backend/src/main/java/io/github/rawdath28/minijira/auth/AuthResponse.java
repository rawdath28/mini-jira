package io.github.rawdath28.minijira.auth;

import io.github.rawdath28.minijira.user.UserResponse;

/**
 * Réponse d'une connexion ou d'une inscription réussie.
 *
 * @param token     le JWT à renvoyer ensuite dans "Authorization: Bearer ..."
 * @param tokenType toujours "Bearer" (convention OAuth2)
 * @param expiresIn durée de validité du token, en secondes
 * @param user      l'utilisateur connecté (sans mot de passe)
 */
public record AuthResponse(String token, String tokenType, long expiresIn, UserResponse user) {
}
