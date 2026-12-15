package io.github.rawdath28.minijira.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** La clé ne se modifie pas : elle est déjà utilisée dans les numéros de tickets. */
public record UpdateProjectRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 2000) String description) {
}
