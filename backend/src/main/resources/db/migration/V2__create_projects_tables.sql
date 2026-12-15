-- =====================================================================
-- V2 : projets et membres des projets
-- =====================================================================

CREATE TABLE projects (
    id                  BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    -- La clé courte du projet, comme dans Jira : "MJ", "SHOP", "API2"...
    -- Elle sert de préfixe aux tickets (MJ-1, MJ-2...). Majuscules et
    -- chiffres, commence par une lettre, 2 à 10 caractères.
    -- (Colonne "project_key" et pas "key" : KEY est un mot réservé dans
    --  plusieurs bases de données, on évite les surprises.)
    project_key         VARCHAR(10)  NOT NULL UNIQUE
                        CHECK (project_key ~ '^[A-Z][A-Z0-9]{1,9}$'),

    name                VARCHAR(100) NOT NULL,
    description         TEXT,

    -- Le créateur du projet. REFERENCES = clé étrangère : la base refuse
    -- un owner_id qui ne correspond à aucun utilisateur.
    owner_id            BIGINT       NOT NULL REFERENCES users (id),

    -- Prochain numéro de ticket (MJ-1, MJ-2...). Servira à l'étape tickets.
    next_ticket_number  INTEGER      NOT NULL DEFAULT 1,

    created_at          TIMESTAMP    NOT NULL DEFAULT now()
);

-- Table de jointure "plusieurs-à-plusieurs" : un projet a plusieurs membres,
-- un utilisateur peut être membre de plusieurs projets.
CREATE TABLE project_members (
    -- ON DELETE CASCADE : si on supprime le projet (ou l'utilisateur),
    -- ses lignes d'appartenance disparaissent automatiquement.
    project_id  BIGINT NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    user_id     BIGINT NOT NULL REFERENCES users (id)    ON DELETE CASCADE,

    -- Clé primaire composée : impossible d'ajouter deux fois le même membre.
    PRIMARY KEY (project_id, user_id)
);

-- Index pour retrouver vite "les projets d'un utilisateur".
-- (La clé primaire couvre déjà la recherche par project_id.)
CREATE INDEX idx_project_members_user ON project_members (user_id);
