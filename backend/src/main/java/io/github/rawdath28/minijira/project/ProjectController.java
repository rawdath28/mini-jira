package io.github.rawdath28.minijira.project;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.github.rawdath28.minijira.auth.CurrentUser;
import io.github.rawdath28.minijira.user.UserResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

/**
 * API des projets. On identifie un projet par sa clé dans l'URL
 * (/api/projects/MJ), plus lisible qu'un id numérique, comme dans Jira.
 */
@Tag(name = "Projets")
@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse create(@Valid @RequestBody CreateProjectRequest request,
                                  @AuthenticationPrincipal Jwt jwt) {
        return projectService.create(request, CurrentUser.from(jwt));
    }

    @GetMapping
    public List<ProjectResponse> findAll(@AuthenticationPrincipal Jwt jwt) {
        return projectService.findAll(CurrentUser.from(jwt));
    }

    @GetMapping("/{key}")
    public ProjectResponse findByKey(@PathVariable String key, @AuthenticationPrincipal Jwt jwt) {
        return projectService.findByKey(key, CurrentUser.from(jwt));
    }

    @PutMapping("/{key}")
    public ProjectResponse update(@PathVariable String key,
                                  @Valid @RequestBody UpdateProjectRequest request,
                                  @AuthenticationPrincipal Jwt jwt) {
        return projectService.update(key, request, CurrentUser.from(jwt));
    }

    /** 204 No Content : succès, et rien à renvoyer. */
    @DeleteMapping("/{key}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String key, @AuthenticationPrincipal Jwt jwt) {
        projectService.delete(key, CurrentUser.from(jwt));
    }

    @GetMapping("/{key}/members")
    public List<UserResponse> findMembers(@PathVariable String key, @AuthenticationPrincipal Jwt jwt) {
        return projectService.findMembers(key, CurrentUser.from(jwt));
    }

    @PostMapping("/{key}/members")
    @ResponseStatus(HttpStatus.CREATED)
    public List<UserResponse> addMember(@PathVariable String key,
                                        @Valid @RequestBody AddMemberRequest request,
                                        @AuthenticationPrincipal Jwt jwt) {
        return projectService.addMember(key, request.userId(), CurrentUser.from(jwt));
    }

    @DeleteMapping("/{key}/members/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeMember(@PathVariable String key, @PathVariable Long userId,
                             @AuthenticationPrincipal Jwt jwt) {
        projectService.removeMember(key, userId, CurrentUser.from(jwt));
    }
}
