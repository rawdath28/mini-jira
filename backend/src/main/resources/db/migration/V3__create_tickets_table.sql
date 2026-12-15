-- =====================================================================
-- V3 : tickets
-- =====================================================================

CREATE TABLE tickets (
    id           BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    -- Si le projet est supprimé, ses tickets aussi.
    project_id   BIGINT       NOT NULL REFERENCES projects (id) ON DELETE CASCADE,

    -- Numéro du ticket DANS son projet : MJ-1, MJ-2... La clé affichée
    -- ("MJ-1") n'est pas stockée : elle se calcule (clé projet + numéro).
    number       INTEGER      NOT NULL,

    type         VARCHAR(10)  NOT NULL CHECK (type IN ('STORY', 'TASK', 'BUG')),
    title        VARCHAR(200) NOT NULL,
    description  TEXT,
    status       VARCHAR(20)  NOT NULL DEFAULT 'TODO'
                 CHECK (status IN ('TODO', 'IN_PROGRESS', 'IN_REVIEW', 'DONE')),
    priority     VARCHAR(10)  NOT NULL DEFAULT 'MEDIUM'
                 CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),

    -- Qui a créé le ticket, et à qui il est assigné (facultatif).
    -- ON DELETE SET NULL : si l'assigné est supprimé, le ticket reste, sans assigné.
    reporter_id  BIGINT       NOT NULL REFERENCES users (id),
    assignee_id  BIGINT       REFERENCES users (id) ON DELETE SET NULL,

    created_at   TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at   TIMESTAMP    NOT NULL DEFAULT now(),

    -- Pas deux tickets "MJ-1" dans le même projet.
    UNIQUE (project_id, number)
);

CREATE INDEX idx_tickets_assignee ON tickets (assignee_id);
