-- =====================================================================
-- V4 : commentaires sur les tickets
-- =====================================================================

CREATE TABLE comments (
    id          BIGINT    GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    -- Ticket supprimé -> ses commentaires aussi.
    ticket_id   BIGINT    NOT NULL REFERENCES tickets (id) ON DELETE CASCADE,
    author_id   BIGINT    NOT NULL REFERENCES users (id),

    content     TEXT      NOT NULL CHECK (length(trim(content)) > 0),

    created_at  TIMESTAMP NOT NULL DEFAULT now(),
    updated_at  TIMESTAMP NOT NULL DEFAULT now()
);

-- On affiche toujours les commentaires d'UN ticket, par date : index adapté.
CREATE INDEX idx_comments_ticket ON comments (ticket_id, created_at);
