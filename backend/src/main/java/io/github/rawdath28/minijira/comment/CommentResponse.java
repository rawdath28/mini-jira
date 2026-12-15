package io.github.rawdath28.minijira.comment;

import java.time.LocalDateTime;

import io.github.rawdath28.minijira.user.UserResponse;

/** @param edited true si le commentaire a été modifié après sa création */
public record CommentResponse(
        Long id,
        String ticketKey,
        UserResponse author,
        String content,
        boolean edited,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) {

    public static CommentResponse from(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getTicket().getKey(),
                UserResponse.from(comment.getAuthor()),
                comment.getContent(),
                // Hibernate remplit les deux dates à la création, avec quelques
                // microsecondes d'écart : on tolère 1 seconde.
                comment.getUpdatedAt() != null && comment.getCreatedAt() != null
                        && comment.getUpdatedAt().isAfter(comment.getCreatedAt().plusSeconds(1)),
                comment.getCreatedAt(),
                comment.getUpdatedAt());
    }
}
