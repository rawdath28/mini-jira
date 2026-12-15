package io.github.rawdath28.minijira.project;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.rawdath28.minijira.auth.CurrentUser;
import io.github.rawdath28.minijira.common.ConflictException;
import io.github.rawdath28.minijira.common.ForbiddenException;
import io.github.rawdath28.minijira.common.NotFoundException;
import io.github.rawdath28.minijira.user.Role;
import io.github.rawdath28.minijira.user.User;
import io.github.rawdath28.minijira.user.UserResponse;
import io.github.rawdath28.minijira.user.UserService;

/**
 * Règles métier des projets.
 *
 * <p>Qui peut faire quoi :</p>
 * <ul>
 *   <li>Créer un projet : ADMIN ou MANAGER.</li>
 *   <li>Voir un projet et ses membres : ses membres, et les ADMIN.</li>
 *   <li>Modifier, supprimer, gérer les membres : son propriétaire, et les ADMIN.</li>
 * </ul>
 *
 * <p>Les méthodes renvoient des DTO, pas des entités : la conversion se fait
 * ici, pendant la transaction, là où Hibernate peut encore charger les
 * relations LAZY (owner, members).</p>
 */
@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final UserService userService;

    public ProjectService(ProjectRepository projectRepository, UserService userService) {
        this.projectRepository = projectRepository;
        this.userService = userService;
    }

    @Transactional
    public ProjectResponse create(CreateProjectRequest request, CurrentUser current) {
        if (current.role() == Role.MEMBER) {
            throw new ForbiddenException("Seuls un ADMIN ou un MANAGER peuvent créer un projet");
        }
        if (projectRepository.existsByKey(request.key())) {
            throw new ConflictException("La clé de projet " + request.key() + " est déjà utilisée");
        }
        User owner = userService.findById(current.id());
        Project project = new Project(request.key(), request.name(), request.description(), owner);
        return ProjectResponse.from(projectRepository.save(project));
    }

    /** Un ADMIN voit tout ; les autres ne voient que leurs projets. */
    @Transactional(readOnly = true)
    public List<ProjectResponse> findAll(CurrentUser current) {
        List<Project> projects = current.isAdmin()
                ? projectRepository.findAllWithOwner()
                : projectRepository.findAllByMemberId(current.id());
        return projects.stream().map(ProjectResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProjectResponse findByKey(String key, CurrentUser current) {
        return ProjectResponse.from(getVisibleProject(key, current));
    }

    @Transactional
    public ProjectResponse update(String key, UpdateProjectRequest request, CurrentUser current) {
        Project project = getManageableProject(key, current);
        project.setName(request.name());
        project.setDescription(request.description());
        // Pas besoin d'appeler save() : l'entité est "managée" par Hibernate,
        // ses modifications sont enregistrées automatiquement à la fin de la
        // transaction (on appelle ça le "dirty checking").
        return ProjectResponse.from(project);
    }

    @Transactional
    public void delete(String key, CurrentUser current) {
        projectRepository.delete(getManageableProject(key, current));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findMembers(String key, CurrentUser current) {
        return getVisibleProject(key, current).getMembers().stream()
                .sorted(Comparator.comparing(User::getId))
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public List<UserResponse> addMember(String key, Long userId, CurrentUser current) {
        Project project = getManageableProject(key, current);
        if (project.isMember(userId)) {
            throw new ConflictException("Cet utilisateur est déjà membre du projet");
        }
        project.addMember(userService.findById(userId));
        return findMembers(key, current);
    }

    @Transactional
    public void removeMember(String key, Long userId, CurrentUser current) {
        Project project = getManageableProject(key, current);
        if (project.isOwner(userId)) {
            throw new ConflictException("Impossible de retirer le propriétaire du projet");
        }
        if (!project.isMember(userId)) {
            throw new NotFoundException("Cet utilisateur n'est pas membre du projet");
        }
        project.removeMember(userService.findById(userId));
    }

    // --- Vérifications de droits, réutilisées partout (et par les tickets) ---

    /**
     * Le projet, si l'utilisateur a le droit de le voir.
     * Pas de @Transactional ici : on l'appelle toujours depuis une méthode
     * qui en a déjà un (ici ou dans TicketService).
     */
    public Project getVisibleProject(String key, CurrentUser current) {
        Project project = projectRepository.findByKey(key)
                .orElseThrow(() -> new NotFoundException("Projet introuvable : " + key));
        checkVisible(project, current);
        return project;
    }

    /** Pareil, avec un verrou en écriture (voir ProjectRepository.findByKeyForUpdate). */
    public Project getVisibleProjectForUpdate(String key, CurrentUser current) {
        Project project = projectRepository.findByKeyForUpdate(key)
                .orElseThrow(() -> new NotFoundException("Projet introuvable : " + key));
        checkVisible(project, current);
        return project;
    }

    private void checkVisible(Project project, CurrentUser current) {
        if (!current.isAdmin() && !project.isMember(current.id())) {
            throw new ForbiddenException("Vous n'êtes pas membre de ce projet");
        }
    }

    /** Le projet, si l'utilisateur a le droit de le gérer (propriétaire ou ADMIN). */
    private Project getManageableProject(String key, CurrentUser current) {
        Project project = getVisibleProject(key, current);
        if (!current.isAdmin() && !project.isOwner(current.id())) {
            throw new ForbiddenException("Seul le propriétaire du projet ou un ADMIN peut faire cette action");
        }
        return project;
    }
}
