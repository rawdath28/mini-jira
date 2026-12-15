package io.github.rawdath28.minijira.ticket;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.rawdath28.minijira.auth.CurrentUser;
import io.github.rawdath28.minijira.common.ConflictException;
import io.github.rawdath28.minijira.common.ForbiddenException;
import io.github.rawdath28.minijira.common.NotFoundException;
import io.github.rawdath28.minijira.project.Project;
import io.github.rawdath28.minijira.project.ProjectService;
import io.github.rawdath28.minijira.user.User;
import io.github.rawdath28.minijira.user.UserService;

/**
 * Règles métier des tickets.
 *
 * <ul>
 *   <li>Tout membre du projet (et tout ADMIN) peut créer, voir, modifier,
 *       déplacer et assigner les tickets du projet.</li>
 *   <li>On ne peut assigner un ticket qu'à un membre du projet.</li>
 *   <li>Supprimer : l'auteur du ticket, le propriétaire du projet, ou un ADMIN.</li>
 *   <li>Le statut suit le workflow défini dans {@link TicketStatus}.</li>
 * </ul>
 */
@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final ProjectService projectService;
    private final UserService userService;

    public TicketService(TicketRepository ticketRepository, ProjectService projectService,
                         UserService userService) {
        this.ticketRepository = ticketRepository;
        this.projectService = projectService;
        this.userService = userService;
    }

    @Transactional
    public TicketResponse create(String projectKey, CreateTicketRequest request, CurrentUser current) {
        // Verrou sur la ligne du projet : si deux personnes créent un ticket au
        // même instant, la 2e attend la fin de la 1re. Sans ça, les deux
        // pourraient lire le même compteur et créer deux "MJ-5" (la contrainte
        // UNIQUE de la base les bloquerait, mais avec une erreur 500).
        Project project = projectService.getVisibleProjectForUpdate(projectKey, current);

        User reporter = userService.findById(current.id());
        Ticket ticket = new Ticket(
                project,
                project.takeNextTicketNumber(),
                request.type(),
                request.title(),
                request.description(),
                request.priority() != null ? request.priority() : Priority.MEDIUM,
                reporter);
        if (request.assigneeId() != null) {
            ticket.setAssignee(findAssignableUser(project, request.assigneeId()));
        }
        return TicketResponse.from(ticketRepository.save(ticket));
    }

    /**
     * Les tickets d'un projet, avec filtres facultatifs.
     * On filtre en Java : un projet a au plus quelques centaines de tickets.
     * Avec des millions de lignes, on filtrerait en SQL.
     */
    @Transactional(readOnly = true)
    public List<TicketResponse> findAll(String projectKey, TicketStatus status, Long assigneeId,
                                        TicketType type, CurrentUser current) {
        Project project = projectService.getVisibleProject(projectKey, current);
        return ticketRepository.findAllByProjectId(project.getId()).stream()
                .filter(t -> status == null || t.getStatus() == status)
                .filter(t -> type == null || t.getType() == type)
                .filter(t -> assigneeId == null
                        || (t.getAssignee() != null && t.getAssignee().getId().equals(assigneeId)))
                .map(TicketResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TicketResponse findByKey(String ticketKey, CurrentUser current) {
        return TicketResponse.from(getVisibleTicket(ticketKey, current));
    }

    @Transactional
    public TicketResponse update(String ticketKey, UpdateTicketRequest request, CurrentUser current) {
        Ticket ticket = getVisibleTicket(ticketKey, current);
        ticket.setType(request.type());
        ticket.setTitle(request.title());
        ticket.setDescription(request.description());
        ticket.setPriority(request.priority());
        return TicketResponse.from(ticket);
    }

    @Transactional
    public TicketResponse changeStatus(String ticketKey, TicketStatus status, CurrentUser current) {
        Ticket ticket = getVisibleTicket(ticketKey, current);
        ticket.changeStatus(status); // lève une ConflictException (409) si interdit
        return TicketResponse.from(ticket);
    }

    @Transactional
    public TicketResponse assign(String ticketKey, Long assigneeId, CurrentUser current) {
        Ticket ticket = getVisibleTicket(ticketKey, current);
        ticket.setAssignee(assigneeId == null ? null : findAssignableUser(ticket.getProject(), assigneeId));
        return TicketResponse.from(ticket);
    }

    @Transactional
    public void delete(String ticketKey, CurrentUser current) {
        Ticket ticket = getVisibleTicket(ticketKey, current);
        boolean allowed = current.isAdmin()
                || ticket.getReporter().getId().equals(current.id())
                || ticket.getProject().isOwner(current.id());
        if (!allowed) {
            throw new ForbiddenException(
                    "Seuls l'auteur du ticket, le propriétaire du projet ou un ADMIN peuvent le supprimer");
        }
        ticketRepository.delete(ticket);
    }

    // --- Outils internes -------------------------------------------------------

    /** Le ticket "MJ-12", si l'utilisateur peut voir son projet. Utilisé aussi par les commentaires. */
    public Ticket getVisibleTicket(String ticketKey, CurrentUser current) {
        TicketKey key = TicketKey.parse(ticketKey);
        // On vérifie d'abord l'accès au projet (403 si non-membre)...
        projectService.getVisibleProject(key.projectKey(), current);
        // ...puis on cherche le ticket (404 s'il n'existe pas).
        return ticketRepository.findByProjectKeyAndNumber(key.projectKey(), key.number())
                .orElseThrow(() -> new NotFoundException("Ticket introuvable : " + ticketKey));
    }

    private User findAssignableUser(Project project, Long userId) {
        if (!project.isMember(userId)) {
            throw new ConflictException("On ne peut assigner un ticket qu'à un membre du projet");
        }
        return userService.findById(userId);
    }

    /** "MJ-12" découpé en "MJ" et 12. */
    private record TicketKey(String projectKey, int number) {

        static TicketKey parse(String value) {
            int dash = value.lastIndexOf('-');
            if (dash <= 0 || dash == value.length() - 1) {
                throw new NotFoundException("Ticket introuvable : " + value);
            }
            try {
                return new TicketKey(value.substring(0, dash), Integer.parseInt(value.substring(dash + 1)));
            } catch (NumberFormatException e) {
                throw new NotFoundException("Ticket introuvable : " + value);
            }
        }
    }
}
