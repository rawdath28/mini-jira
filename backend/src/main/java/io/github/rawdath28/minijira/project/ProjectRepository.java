package io.github.rawdath28.minijira.project;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import jakarta.persistence.LockModeType;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findByKey(String key);

    boolean existsByKey(String key);

    /**
     * Comme findByKey, mais pose un verrou en écriture sur la ligne
     * ("SELECT ... FOR UPDATE" en SQL) jusqu'à la fin de la transaction.
     * Utilisé pour attribuer les numéros de tickets sans doublon.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Project p where p.key = :key")
    Optional<Project> findByKeyForUpdate(String key);

    /**
     * Tous les projets, avec leur propriétaire chargé dans la MÊME requête SQL.
     * "join fetch" évite le problème "N+1" : sans lui, Hibernate ferait
     * 1 requête pour les projets + 1 requête par projet pour son owner.
     */
    @Query("select p from Project p join fetch p.owner order by p.createdAt desc")
    List<Project> findAllWithOwner();

    /** Les projets dont l'utilisateur est membre. */
    @Query("""
            select p from Project p
            join fetch p.owner
            join p.members m
            where m.id = :userId
            order by p.createdAt desc
            """)
    List<Project> findAllByMemberId(Long userId);
}
