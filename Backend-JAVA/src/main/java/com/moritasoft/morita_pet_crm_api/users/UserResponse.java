package com.moritasoft.morita_pet_crm_api.users;

import java.time.Instant;

public record UserResponse(
        Long id,
        String fullName,
        String username,
        Role role,
        boolean active,
        Instant createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getUsername(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt());
    }
}
