package io.github.rawdath28.minijira.comment;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query("""
            select c from Comment c
            join fetch c.author
            where c.ticket.id = :ticketId
            order by c.createdAt, c.id
            """)
    List<Comment> findAllByTicketId(Long ticketId);

    /** Le commentaire avec son ticket et son projet : pour vérifier les droits. */
    @Query("""
            select c from Comment c
            join fetch c.author
            join fetch c.ticket t
            join fetch t.project
            where c.id = :id
            """)
    Optional<Comment> findWithTicketById(Long id);
}
