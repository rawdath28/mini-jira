package io.github.rawdath28.minijira.ticket;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.github.rawdath28.minijira.auth.CurrentUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * API des tickets.
 * - Création et liste : rattachées au projet (/api/projects/MJ/tickets).
 * - Un ticket précis : par sa clé, comme dans Jira (/api/tickets/MJ-12).
 *
 * PUT = remplace le contenu. PATCH = modifie UNE partie (statut, assigné).
 */
@Tag(name = "Tickets")
@RestController
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping("/api/projects/{projectKey}/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketResponse create(@PathVariable String projectKey,
                                 @Valid @RequestBody CreateTicketRequest request,
                                 @AuthenticationPrincipal Jwt jwt) {
        return ticketService.create(projectKey, request, CurrentUser.from(jwt));
    }

    /**
     * Filtres facultatifs dans l'URL, ex. :
     * /api/projects/MJ/tickets?status=IN_PROGRESS&type=BUG&assigneeId=3
     */
    @GetMapping("/api/projects/{projectKey}/tickets")
    public List<TicketResponse> findAll(@PathVariable String projectKey,
                                        @RequestParam(required = false) TicketStatus status,
                                        @RequestParam(required = false) Long assigneeId,
                                        @RequestParam(required = false) TicketType type,
                                        @AuthenticationPrincipal Jwt jwt) {
        return ticketService.findAll(projectKey, status, assigneeId, type, CurrentUser.from(jwt));
    }

    @GetMapping("/api/tickets/{ticketKey}")
    public TicketResponse findByKey(@PathVariable String ticketKey, @AuthenticationPrincipal Jwt jwt) {
        return ticketService.findByKey(ticketKey, CurrentUser.from(jwt));
    }

    @PutMapping("/api/tickets/{ticketKey}")
    public TicketResponse update(@PathVariable String ticketKey,
                                 @Valid @RequestBody UpdateTicketRequest request,
                                 @AuthenticationPrincipal Jwt jwt) {
        return ticketService.update(ticketKey, request, CurrentUser.from(jwt));
    }

    /** Déplacer le ticket sur le board. 409 si la transition est interdite. */
    @PatchMapping("/api/tickets/{ticketKey}/status")
    public TicketResponse changeStatus(@PathVariable String ticketKey,
                                       @Valid @RequestBody ChangeStatusRequest request,
                                       @AuthenticationPrincipal Jwt jwt) {
        return ticketService.changeStatus(ticketKey, request.status(), CurrentUser.from(jwt));
    }

    @PatchMapping("/api/tickets/{ticketKey}/assignee")
    public TicketResponse assign(@PathVariable String ticketKey,
                                 @RequestBody AssignTicketRequest request,
                                 @AuthenticationPrincipal Jwt jwt) {
        return ticketService.assign(ticketKey, request.assigneeId(), CurrentUser.from(jwt));
    }

    @DeleteMapping("/api/tickets/{ticketKey}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String ticketKey, @AuthenticationPrincipal Jwt jwt) {
        ticketService.delete(ticketKey, CurrentUser.from(jwt));
    }
}
