package io.github.rawdath28.minijira.project;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import org.hibernate.annotations.CreationTimestamp;

import io.github.rawdath28.minijira.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * Un projet Mini Jira (ex. "MJ - Mini Jira").
 *
 * <p>Deux relations entre entités :</p>
 * <ul>
 *   <li>{@code @ManyToOne owner} : plusieurs projets peuvent avoir le même
 *       propriétaire. En base : une colonne {@code owner_id}.</li>
 *   <li>{@code @ManyToMany members} : relation plusieurs-à-plusieurs,
 *       stockée dans la table de jointure {@code project_members}.</li>
 * </ul>
 *
 * <p>{@code FetchType.LAZY} : Hibernate ne charge l'owner/les membres que si
 * on y accède. C'est plus performant, mais ça impose d'y accéder pendant
 * une transaction (d'où la conversion en DTO dans le service).</p>
 */
@Entity
@Table(name = "projects")
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_key", nullable = false, unique = true, length = 10)
    private String key;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "project_members",
            joinColumns = @JoinColumn(name = "project_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id"))
    private Set<User> members = new HashSet<>();

    @Column(name = "next_ticket_number", nullable = false)
    private int nextTicketNumber = 1;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Project() {
    }

    /** Le propriétaire devient automatiquement membre du projet. */
    public Project(String key, String name, String description, User owner) {
        this.key = key;
        this.name = name;
        this.description = description;
        this.owner = owner;
        this.members.add(owner);
    }

    // --- Règles métier simples, au plus près des données -------------------

    public boolean isMember(Long userId) {
        return members.stream().anyMatch(m -> m.getId().equals(userId));
    }

    public boolean isOwner(Long userId) {
        return owner.getId().equals(userId);
    }

    public void addMember(User user) {
        members.add(user);
    }

    public void removeMember(User user) {
        members.removeIf(m -> m.getId().equals(user.getId()));
    }

    /** Renvoie le numéro du prochain ticket et avance le compteur (MJ-1, MJ-2...). */
    public int takeNextTicketNumber() {
        return nextTicketNumber++;
    }

    // --- Getters / setters ---------------------------------------------------

    public Long getId() {
        return id;
    }

    public String getKey() {
        return key;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public User getOwner() {
        return owner;
    }

    public Set<User> getMembers() {
        return members;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
