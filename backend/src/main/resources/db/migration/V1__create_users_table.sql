-- =====================================================================
-- V1 : création de la table des utilisateurs
-- =====================================================================
-- Flyway exécute ce fichier UNE SEULE FOIS, au démarrage de l'appli.
-- Il retient qu'il l'a fait dans la table "flyway_schema_history".
--
-- Règle d'or : une migration déjà exécutée ne se modifie JAMAIS.
-- Pour changer la table plus tard, on crée un nouveau fichier
-- (V2__..., V3__...). Sinon Flyway refuse de démarrer (checksum différent).
--
-- Nom du fichier : V<numéro>__<description>.sql  (DEUX underscores)
-- =====================================================================

-- "users" au pluriel : "user" est un mot réservé en PostgreSQL.
CREATE TABLE users (
    -- Clé primaire auto-incrémentée par PostgreSQL.
    -- GENERATED ALWAYS AS IDENTITY = la version SQL standard de SERIAL.
    -- BIGINT (64 bits) correspond au type Long en Java.
    id          BIGINT       GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    -- UNIQUE : deux comptes ne peuvent pas avoir le même email.
    -- La base le garantit, même si le code Java oublie de vérifier.
    email       VARCHAR(255) NOT NULL UNIQUE,

    -- On ne stocke JAMAIS le mot de passe en clair, seulement son hash
    -- (BCrypt plus tard, avec Spring Security). Un hash BCrypt fait 60
    -- caractères ; 255 laisse de la marge si on change d'algorithme.
    password    VARCHAR(255) NOT NULL,

    -- En SQL on écrit en snake_case ; en Java ce sera firstName / lastName.
    first_name  VARCHAR(100) NOT NULL,
    last_name   VARCHAR(100) NOT NULL,

    -- Le rôle est stocké en TEXTE ('ADMIN', 'MANAGER', 'MEMBER').
    -- Le CHECK refuse toute autre valeur, directement dans la base.
    role        VARCHAR(20)  NOT NULL
                CHECK (role IN ('ADMIN', 'MANAGER', 'MEMBER')),

    -- Date de création, remplie automatiquement si on ne la donne pas.
    -- TIMESTAMP (sans fuseau horaire) correspond à LocalDateTime en Java.
    created_at  TIMESTAMP    NOT NULL DEFAULT now()
);
