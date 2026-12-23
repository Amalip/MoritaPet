package com.moritasoft.morita_pet_crm_api.auth;

import com.moritasoft.morita_pet_crm_api.users.Role;

public record AuthenticatedUser(
        Long userId,
        Long companyId,
        String username,
        Role role) {
}

