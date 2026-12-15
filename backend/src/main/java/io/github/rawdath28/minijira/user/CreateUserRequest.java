package io.github.rawdath28.minijira.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO d'ENTRÉE : le JSON que le client envoie pour créer un utilisateur.
 *
 * <p>{@link UserResponse} = ce qui SORT de l'API (sans mot de passe).
 * {@code CreateUserRequest} = ce qui ENTRE (avec mot de passe, puisqu'on crée un compte).</p>
 *
 * <p>Les annotations de validation sont vérifiées par Spring grâce à
 * {@code @Valid} dans le controller. Si une règle n'est pas respectée, le
 * controller n'est même pas appelé : le client reçoit directement un 400.</p>
 *
 * <p>Note : les longueurs max reprennent celles de la table SQL (255 / 100),
 * pour refuser proprement une valeur trop longue au lieu d'une erreur SQL.</p>
 */
public record CreateUserRequest(

        @NotBlank @Email @Size(max = 255)
        String email,

        @NotBlank @Size(min = 8, max = 72) // 72 = limite de BCrypt
        String password,

        @NotBlank @Size(max = 100)
        String firstName,

        @NotBlank @Size(max = 100)
        String lastName,

        // Provisoire : à l'étape "auth", l'inscription publique donnera
        // toujours MEMBER, et seul un ADMIN pourra choisir le rôle.
        @NotNull
        Role role) {
}
