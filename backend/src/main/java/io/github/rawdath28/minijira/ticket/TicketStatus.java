package io.github.rawdath28.minijira.ticket;

import java.util.Set;

/**
 * Les colonnes du board, et le WORKFLOW : quelles transitions sont permises.
 *
 * <pre>
 *   TODO        -> IN_PROGRESS            (on commence)
 *   IN_PROGRESS -> IN_REVIEW ou TODO      (on termine, ou on remet à plus tard)
 *   IN_REVIEW   -> DONE ou IN_PROGRESS    (revue validée, ou refusée)
 *   DONE        -> IN_PROGRESS            (réouverture)
 * </pre>
 *
 * <p>Interdit par exemple : TODO -> DONE directement (on ne saute pas la
 * revue), ou DONE -> TODO.</p>
 *
 * <p>La règle est dans l'enum lui-même : c'est la source unique de vérité,
 * utilisée par le service ET renvoyée au front (pour griser les colonnes
 * où on ne peut pas déposer un ticket).</p>
 */
public enum TicketStatus {
    TODO,
    IN_PROGRESS,
    IN_REVIEW,
    DONE;

    /** Les statuts vers lesquels on peut aller depuis celui-ci. */
    public Set<TicketStatus> allowedTransitions() {
        // "switch expression" (Java 14+) : chaque cas renvoie une valeur.
        return switch (this) {
            case TODO -> Set.of(IN_PROGRESS);
            case IN_PROGRESS -> Set.of(TODO, IN_REVIEW);
            case IN_REVIEW -> Set.of(IN_PROGRESS, DONE);
            case DONE -> Set.of(IN_PROGRESS);
        };
    }

    public boolean canTransitionTo(TicketStatus target) {
        return allowedTransitions().contains(target);
    }
}
