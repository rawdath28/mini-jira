package io.github.rawdath28.minijira.ticket;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    /**
     * Un ticket par "MJ" + 12. "left join fetch" pour l'assigné car il peut
     * être absent (un "join" simple exclurait les tickets sans assigné).
     */
    @Query("""
            select t from Ticket t
            join fetch t.project p
            join fetch t.reporter
            left join fetch t.assignee
            where p.key = :projectKey and t.number = :number
            """)
    Optional<Ticket> findByProjectKeyAndNumber(String projectKey, int number);

    @Query("""
            select t from Ticket t
            join fetch t.project p
            join fetch t.reporter
            left join fetch t.assignee
            where p.id = :projectId
            order by t.number
            """)
    List<Ticket> findAllByProjectId(Long projectId);
}
