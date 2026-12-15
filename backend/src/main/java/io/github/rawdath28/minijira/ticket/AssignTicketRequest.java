package io.github.rawdath28.minijira.ticket;

/** assigneeId = null pour désassigner le ticket. */
public record AssignTicketRequest(Long assigneeId) {
}
