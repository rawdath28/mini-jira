package io.github.rawdath28.minijira.ticket;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Modification du contenu. Statut et assigné ont leurs propres routes. */
public record UpdateTicketRequest(
        @NotNull TicketType type,
        @NotBlank @Size(max = 200) String title,
        @Size(max = 10000) String description,
        @NotNull Priority priority) {
}
