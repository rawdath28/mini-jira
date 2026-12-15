package io.github.rawdath28.minijira.auth;

import jakarta.validation.constraints.NotBlank;

/** Identifiants envoyés pour se connecter. */
public record LoginRequest(
        @NotBlank String email,
        @NotBlank String password) {
}
