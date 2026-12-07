package io.github.rawdath28.minijira.user;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * Un utilisateur de Mini Jira.
 *
 * <p>Une <b>entité JPA</b> est une classe Java dont chaque objet correspond à
 * une ligne d'une table. Hibernate (l'implémentation de JPA utilisée par
 * Spring) fait la traduction objet &lt;-&gt; SQL à notre place.</p>
 *
 * <p>Important : la table n'est PAS créée par Hibernate. C'est Flyway qui la
 * crée (fichier {@code V1__create_users_table.sql}). Avec
 * {@code spring.jpa.hibernate.ddl-auto=validate}, Hibernate se contente de
 * VÉRIFIER au démarrage que cette classe correspond bien à la table. Si un
 * nom de colonne ou un type ne colle pas, l'appli refuse de démarrer.
 * C'est voulu : on découvre l'erreur tout de suite, pas en production.</p>
 */
@Entity                 // "cette classe est gérée par JPA"
@Table(name = "users")  // nom exact de la table (sinon JPA chercherait "user")
public class User {

    /**
     * Clé primaire. IDENTITY = c'est PostgreSQL qui génère la valeur
     * (GENERATED ALWAYS AS IDENTITY). Avant le premier save(), id vaut null.
     * On utilise Long (objet) et pas long (primitif) pour pouvoir avoir null.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** nullable = false et unique = true reprennent les contraintes du SQL. */
    @Column(nullable = false, unique = true, length = 255)
    private String email;

    /**
     * Le HASH du mot de passe, jamais le mot de passe en clair.
     * Plus tard, ne jamais renvoyer ce champ dans une réponse d'API :
     * on passera par un DTO qui ne le contient pas.
     */
    @Column(nullable = false, length = 255)
    private String password;

    /**
     * En Java : camelCase. En SQL : snake_case.
     * Spring Boot convertit automatiquement firstName -> first_name,
     * mais l'écrire explicitement rend le lien évident à la lecture.
     */
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    /**
     * EnumType.STRING : on stocke le NOM ("ADMIN") et pas la position (0).
     * Sans cette annotation, JPA utiliserait ORDINAL par défaut (dangereux).
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    /**
     * @CreationTimestamp : Hibernate remplit ce champ avec la date du moment
     * au premier enregistrement. updatable = false : la date ne bouge plus
     * ensuite, même si on modifie l'utilisateur.
     * LocalDateTime correspond au type SQL TIMESTAMP (sans fuseau).
     */
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Constructeur sans argument : OBLIGATOIRE pour JPA, qui s'en sert pour
     * recréer l'objet quand il lit une ligne en base.
     * "protected" : JPA peut l'utiliser, mais le reste du code est poussé à
     * passer par le constructeur ci-dessous, qui exige tous les champs.
     */
    protected User() {
    }

    /**
     * Le constructeur à utiliser dans notre code.
     * Pas d'id ni de createdAt : ils sont générés automatiquement.
     */
    public User(String email, String password, String firstName, String lastName, Role role) {
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
    }

    // --- Getters / setters -------------------------------------------------
    // Pas de setter pour id ni createdAt : personne ne doit les modifier
    // à la main, c'est la base / Hibernate qui s'en occupent.

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
