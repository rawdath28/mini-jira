package io.github.rawdath28.minijira.ticket;

import jakarta.validation.constraints.NotNull;

public record ChangeStatusRequest(@NotNull TicketStatus status) {
}
