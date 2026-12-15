package io.github.rawdath28.minijira.ticket;

/** Les types de tickets, comme dans Jira. */
public enum TicketType {
    /** Une fonctionnalité vue par l'utilisateur ("En tant que..., je veux..."). */
    STORY,
    /** Une tâche technique. */
    TASK,
    /** Un bug à corriger. */
    BUG
}
