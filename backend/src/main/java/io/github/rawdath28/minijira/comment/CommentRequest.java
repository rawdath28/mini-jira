package io.github.rawdath28.minijira.comment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Utilisé pour créer ET pour modifier un commentaire. */
public record CommentRequest(@NotBlank @Size(max = 5000) String content) {
}
