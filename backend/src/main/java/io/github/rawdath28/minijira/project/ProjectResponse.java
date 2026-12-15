package io.github.rawdath28.minijira.project;

import java.time.LocalDateTime;

import io.github.rawdath28.minijira.user.UserResponse;

public record ProjectResponse(
        Long id,
        String key,
        String name,
        String description,
        UserResponse owner,
        LocalDateTime createdAt) {

    public static ProjectResponse from(Project project) {
        return new ProjectResponse(
                project.getId(),
                project.getKey(),
                project.getName(),
                project.getDescription(),
                UserResponse.from(project.getOwner()),
                project.getCreatedAt());
    }
}
