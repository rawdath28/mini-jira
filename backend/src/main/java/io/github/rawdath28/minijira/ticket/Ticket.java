package io.github.rawdath28.minijira.ticket;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import io.github.rawdath28.minijira.common.ConflictException;
import io.github.rawdath28.minijira.project.Project;
import io.github.rawdath28.minijira.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tickets")
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(nullable = false)
    private int number;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TicketType type;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketStatus status = TicketStatus.TODO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Priority priority;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_id", nullable = false)
    private User reporter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private User assignee;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /** Mis à jour automatiquement par Hibernate à chaque modification. */
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Ticket() {
    }

    public Ticket(Project project, int number, TicketType type, String title,
                  String description, Priority priority, User reporter) {
        this.project = project;
        this.number = number;
        this.type = type;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.reporter = reporter;
    }

    /**
     * Change le statut EN RESPECTANT LE WORKFLOW.
     * La règle est dans l'entité : impossible de contourner le workflow,
     * quel que soit l'endroit du code qui modifie le ticket.
     * (C'est le principe d'un "modèle riche" plutôt qu'un simple sac de setters.)
     */
    public void changeStatus(TicketStatus target) {
        if (target == status) {
            return;
        }
        if (!status.canTransitionTo(target)) {
            throw new ConflictException("Transition interdite : " + status + " -> " + target
                    + ". Possibles depuis " + status + " : " + status.allowedTransitions());
        }
        this.status = target;
    }

    /** La clé affichée, ex. "MJ-12". */
    public String getKey() {
        return project.getKey() + "-" + number;
    }

    // --- Getters / setters ---------------------------------------------------

    public Long getId() {
        return id;
    }

    public Project getProject() {
        return project;
    }

    public int getNumber() {
        return number;
    }

    public TicketType getType() {
        return type;
    }

    public void setType(TicketType type) {
        this.type = type;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /** Pas de setStatus() : on passe obligatoirement par changeStatus(). */
    public TicketStatus getStatus() {
        return status;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public User getReporter() {
        return reporter;
    }

    public User getAssignee() {
        return assignee;
    }

    public void setAssignee(User assignee) {
        this.assignee = assignee;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
