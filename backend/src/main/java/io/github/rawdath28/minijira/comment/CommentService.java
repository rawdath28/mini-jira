package io.github.rawdath28.minijira.comment;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.rawdath28.minijira.auth.CurrentUser;
import io.github.rawdath28.minijira.common.ForbiddenException;
import io.github.rawdath28.minijira.common.NotFoundException;
import io.github.rawdath28.minijira.project.ProjectService;
import io.github.rawdath28.minijira.ticket.Ticket;
import io.github.rawdath28.minijira.ticket.TicketService;
import io.github.rawdath28.minijira.user.UserService;

/**
 * Règles des commentaires :
 * - lire et écrire : les membres du projet (et les ADMIN) ;
 * - modifier : seulement son auteur ;
 * - supprimer : son auteur ou un ADMIN.
 */
@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final TicketService ticketService;
    private final ProjectService projectService;
    private final UserService userService;

    public CommentService(CommentRepository commentRepository, TicketService ticketService,
                          ProjectService projectService, UserService userService) {
        this.commentRepository = commentRepository;
        this.ticketService = ticketService;
        this.projectService = projectService;
        this.userService = userService;
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> findAll(String ticketKey, CurrentUser current) {
        Ticket ticket = ticketService.getVisibleTicket(ticketKey, current);
        return commentRepository.findAllByTicketId(ticket.getId()).stream()
                .map(CommentResponse::from)
                .toList();
    }

    @Transactional
    public CommentResponse create(String ticketKey, CommentRequest request, CurrentUser current) {
        Ticket ticket = ticketService.getVisibleTicket(ticketKey, current);
        Comment comment = new Comment(ticket, userService.findById(current.id()), request.content().trim());
        return CommentResponse.from(commentRepository.saveAndFlush(comment));
    }

    @Transactional
    public CommentResponse update(Long id, CommentRequest request, CurrentUser current) {
        Comment comment = getVisibleComment(id, current);
        if (!comment.isWrittenBy(current.id())) {
            throw new ForbiddenException("Seul l'auteur peut modifier son commentaire");
        }
        comment.setContent(request.content().trim());
        // flush : envoie l'UPDATE tout de suite pour que @UpdateTimestamp
        // remplisse updatedAt avant qu'on construise la réponse.
        commentRepository.flush();
        return CommentResponse.from(comment);
    }

    @Transactional
    public void delete(Long id, CurrentUser current) {
        Comment comment = getVisibleComment(id, current);
        if (!current.isAdmin() && !comment.isWrittenBy(current.id())) {
            throw new ForbiddenException("Seuls l'auteur ou un ADMIN peuvent supprimer ce commentaire");
        }
        commentRepository.delete(comment);
    }

    private Comment getVisibleComment(Long id, CurrentUser current) {
        Comment comment = commentRepository.findWithTicketById(id)
                .orElseThrow(() -> new NotFoundException("Commentaire introuvable : " + id));
        // Vérifie que l'utilisateur a accès au projet du ticket (sinon 403).
        projectService.getVisibleProject(comment.getTicket().getProject().getKey(), current);
        return comment;
    }
}
