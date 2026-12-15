package io.github.rawdath28.minijira.project;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateProjectRequest(

        // Même règle que le CHECK SQL : on refuse tôt, avec un message clair.
        @NotBlank
        @Pattern(regexp = "^[A-Z][A-Z0-9]{1,9}$",
                 message = "2 à 10 caractères, majuscules et chiffres, commence par une lettre (ex. MJ)")
        String key,

        @NotBlank @Size(max = 100)
        String name,

        @Size(max = 2000)
        String description) {
}
