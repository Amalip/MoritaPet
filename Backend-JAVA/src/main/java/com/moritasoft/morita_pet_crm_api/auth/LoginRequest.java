package com.moritasoft.morita_pet_crm_api.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;

public record LoginRequest(
        @NotBlank(message = ApiMessages.USERNAME_REQUIRED)
        @Size(max = 60, message = ApiMessages.USERNAME_TOO_LONG)
        String username,

        @NotBlank(message = ApiMessages.PASSWORD_REQUIRED)
        @Size(max = 72, message = ApiMessages.PASSWORD_TOO_LONG)
        String password) {
}
