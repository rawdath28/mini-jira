package io.github.rawdath28.minijira.ticket;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Création d'un ticket. Le statut n'est pas demandé : un ticket commence
 * toujours en TODO. La priorité est facultative (MEDIUM par défaut).
 */
public record CreateTicketRequest(
        @NotNull TicketType type,
        @NotBlank @Size(max = 200) String title,
        @Size(max = 10000) String description,
        Priority priority,
        Long assigneeId) {
}
