package io.github.rawdath28.minijira.ticket;

import java.time.LocalDateTime;
import java.util.List;

import io.github.rawdath28.minijira.user.UserResponse;

/**
 * @param allowedTransitions les statuts possibles depuis le statut actuel :
 *        le front s'en sert pour savoir où le ticket peut être déposé sur le board.
 */
public record TicketResponse(
        Long id,
        String key,
        String projectKey,
        int number,
        TicketType type,
        String title,
        String description,
        TicketStatus status,
        Priority priority,
        UserResponse reporter,
        UserResponse assignee,
        List<TicketStatus> allowedTransitions,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static TicketResponse from(Ticket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getKey(),
                ticket.getProject().getKey(),
                ticket.getNumber(),
                ticket.getType(),
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getStatus(),
                ticket.getPriority(),
                UserResponse.from(ticket.getReporter()),
                // L'assigné peut être null : on ne convertit que s'il existe.
                ticket.getAssignee() == null ? null : UserResponse.from(ticket.getAssignee()),
                ticket.getStatus().allowedTransitions().stream().sorted().toList(),
                ticket.getCreatedAt(),
                ticket.getUpdatedAt());
    }
}
