package io.github.rawdath28.minijira.user;

/**
 * Les rôles possibles d'un utilisateur dans Mini Jira.
 *
 * <p>Un {@code enum} est une liste fermée de valeurs : impossible d'écrire
 * {@code Role.SUPER_ADMIN} par erreur, le compilateur refuse.</p>
 *
 * <p>Attention : ces noms sont stockés tels quels en base (colonne
 * {@code users.role}). Renommer une valeur ici demande donc aussi une
 * migration SQL qui met à jour les lignes existantes.</p>
 */
public enum Role {

    /** Gère tout : utilisateurs, projets, paramètres. */
    ADMIN,

    /** Crée et pilote des projets, assigne les tickets. */
    MANAGER,

    /** Travaille sur les tickets qu'on lui assigne. */
    MEMBER
}
