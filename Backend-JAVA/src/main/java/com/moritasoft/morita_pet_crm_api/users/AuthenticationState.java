package com.moritasoft.morita_pet_crm_api.users;

public record AuthenticationState(
        Long userId,
        String username,
        Role role,
        boolean active,
        Long companyId,
        boolean companyActive) {
}
