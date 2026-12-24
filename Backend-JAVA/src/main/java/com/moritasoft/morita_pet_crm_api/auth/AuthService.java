package com.moritasoft.morita_pet_crm_api.auth;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.moritasoft.morita_pet_crm_api.users.User;
import com.moritasoft.morita_pet_crm_api.users.UserRepository;
import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;
import com.moritasoft.morita_pet_crm_api.utils.SecurityConstants;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username().trim())
                .filter(candidate -> passwordEncoder.matches(request.password(), candidate.getPassword()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        ApiMessages.INVALID_CREDENTIALS));

        assertActive(user);

        return new LoginResponse(
                jwtService.generateToken(user),
                SecurityConstants.BEARER_PREFIX.trim(),
                jwtService.getExpirationMs() / 1000,
                AuthUserResponse.from(user));
    }

    @Transactional(readOnly = true)
    public AuthUserResponse getCurrentUser(AuthenticatedUser principal) {
        User user = userRepository.findWithCompanyById(principal.userId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        ApiMessages.INVALID_CREDENTIALS));

        assertActive(user);
        return AuthUserResponse.from(user);
    }

    private void assertActive(User user) {
        if (!user.isActive() || !user.getCompany().isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    ApiMessages.ACCOUNT_OR_COMPANY_INACTIVE);
        }
    }
}
