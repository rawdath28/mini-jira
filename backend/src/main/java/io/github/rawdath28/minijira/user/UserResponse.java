package io.github.rawdath28.minijira.user;

import java.time.LocalDateTime;
 
public record UserResponse(Long id, String email, String firstName, String lastName,  Role role, LocalDateTime createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getFirstName(), user.getLastName(), user.getRole(), user.getCreatedAt());
    }
}