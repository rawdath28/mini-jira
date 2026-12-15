package io.github.rawdath28.minijira.user;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * Expose l'API HTTP des utilisateurs.
 *
 * <p>Architecture en couches :
 * Controller (HTTP, JSON) -> Service (règles métier) -> Repository (base de données).
 * Le controller ne contient AUCUNE règle métier : il traduit HTTP en appels
 * au service, et convertit les entités en DTO.</p>
 *
 * <p>Il ne renvoie jamais l'entité {@link User}, toujours un {@link UserResponse},
 * pour ne jamais exposer le mot de passe.</p>
 */
@Tag(name = "Utilisateurs")
@RestController               // classe qui répond à des requêtes HTTP, en JSON
@RequestMapping("/api/users") // préfixe commun à toutes les routes ci-dessous
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * POST /api/users : crée un utilisateur.
     * - @RequestBody : Spring convertit le JSON reçu en CreateUserRequest.
     * - @Valid : Spring vérifie les annotations (@NotBlank, @Email...) -> 400 si invalide.
     * - @ResponseStatus(CREATED) : renvoie le VRAI code HTTP 201 au lieu de 200.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody CreateUserRequest request) {
        User user = userService.create(
                request.email(),
                request.password(),
                request.firstName(),
                request.lastName(),
                request.role());
        return UserResponse.from(user);
    }

    /** GET /api/users : liste tous les utilisateurs. */
    @GetMapping
    public List<UserResponse> findAll() {
        return userService.findAll().stream()
                .map(UserResponse::from) // équivaut à user -> UserResponse.from(user)
                .toList();
    }

    /**
     * GET /api/users/{id} : un utilisateur précis.
     * @PathVariable récupère le {id} de l'URL. Si l'id n'existe pas, le
     * service lance NotFoundException -> 404 grâce au GlobalExceptionHandler.
     */
    @GetMapping("/{id}")
    public UserResponse findById(@PathVariable Long id) {
        return UserResponse.from(userService.findById(id));
    }
}
