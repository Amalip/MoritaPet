package com.moritasoft.morita_pet_crm_api.auth;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        AuthUserResponse user) {
}
