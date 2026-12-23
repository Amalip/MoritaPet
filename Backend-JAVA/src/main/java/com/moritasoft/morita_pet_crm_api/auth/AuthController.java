package com.moritasoft.morita_pet_crm_api.auth;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.moritasoft.morita_pet_crm_api.utils.ApiEndpoints;

import jakarta.validation.Valid;

@RestController
@RequestMapping(ApiEndpoints.AUTH)
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping(ApiEndpoints.LOGIN_PATH)
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping(ApiEndpoints.ME_PATH)
    public AuthUserResponse getCurrentUser(
            @AuthenticationPrincipal AuthenticatedUser currentUser) {
        return authService.getCurrentUser(currentUser);
    }
}
