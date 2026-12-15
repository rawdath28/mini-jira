package io.github.rawdath28.minijira.auth;

import org.springframework.security.oauth2.jwt.Jwt;

import io.github.rawdath28.minijira.user.Role;

/**
 * L'utilisateur qui fait la requête, lu depuis son token JWT.
 *
 * <p>Petit objet pratique pour passer "qui agit ?" du controller au service,
 * sans que le service dépende de Spring Security.</p>
 */
public record CurrentUser(Long id, Role role) {

    public static CurrentUser from(Jwt jwt) {
        return new CurrentUser(
                Long.valueOf(jwt.getSubject()),
                Role.valueOf(jwt.getClaimAsString("role")));
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}
