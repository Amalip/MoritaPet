package com.moritasoft.morita_pet_crm_api.auth;

import com.moritasoft.morita_pet_crm_api.users.Role;
import com.moritasoft.morita_pet_crm_api.users.User;

public record AuthUserResponse(
        Long id,
        String fullName,
        String username,
        Role role,
        CompanySummaryResponse company) {

    public static AuthUserResponse from(User user) {
        return new AuthUserResponse(
                user.getId(),
                user.getFullName(),
                user.getUsername(),
                user.getRole(),
                CompanySummaryResponse.from(user.getCompany()));
    }
}
