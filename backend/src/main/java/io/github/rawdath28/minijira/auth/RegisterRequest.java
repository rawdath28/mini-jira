package io.github.rawdath28.minijira.auth;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Inscription publique. Pas de champ "role" : n'importe qui peut s'inscrire,
 * donc on ne le laisse pas choisir ADMIN. Le rôle est forcé à MEMBER.
 */
public record RegisterRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(min = 8, max = 72) String password,
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName) {
}
