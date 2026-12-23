package com.moritasoft.morita_pet_crm_api.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import com.moritasoft.morita_pet_crm_api.companies.Company;
import com.moritasoft.morita_pet_crm_api.users.Role;
import com.moritasoft.morita_pet_crm_api.users.User;
import com.moritasoft.morita_pet_crm_api.users.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final Long COMPANY_ID = 1L;
    private static final Long USER_ID = 10L;
    private static final String USERNAME = "admin";
    private static final String RAW_PASSWORD = "admin123";
    private static final String HASHED_PASSWORD = "$2a$10$hashedPassword";
    private static final String JWT_TOKEN = "mocked.jwt.token";
    private static final long EXPIRATION_MS = 28_800_000L;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private Company activeCompany;
    private User activeUser;

    @BeforeEach
    void setUp() {
        activeCompany = buildCompany(COMPANY_ID, true);
        activeUser = buildUser(USER_ID, activeCompany, true);
    }

    @Nested
    class LoginTests {

        @Test
        void login_shouldReturnLoginResponse_whenCredentialsAreValid() {
            when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(activeUser));
            when(passwordEncoder.matches(RAW_PASSWORD, HASHED_PASSWORD)).thenReturn(true);
            when(jwtService.generateToken(activeUser)).thenReturn(JWT_TOKEN);
            when(jwtService.getExpirationMs()).thenReturn(EXPIRATION_MS);

            LoginResponse response = authService.login(new LoginRequest("  " + USERNAME + "  ", RAW_PASSWORD));

            assertEquals(JWT_TOKEN, response.accessToken());
            assertEquals("Bearer", response.tokenType());
            assertEquals(EXPIRATION_MS / 1000, response.expiresIn());
            assertEquals(USER_ID, response.user().id());
            assertEquals(USERNAME, response.user().username());
            assertEquals(Role.ADMIN, response.user().role());
            assertEquals(COMPANY_ID, response.user().company().id());
            assertEquals("MASVET", response.user().company().name());

            verify(userRepository).findByUsername(USERNAME);
            verify(jwtService).generateToken(activeUser);
        }

        @Test
        void login_shouldThrow401_whenUserDoesNotExist() {
            when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> authService.login(new LoginRequest(USERNAME, RAW_PASSWORD)));

            assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
            verify(passwordEncoder, never()).matches(RAW_PASSWORD, HASHED_PASSWORD);
            verify(jwtService, never()).generateToken(activeUser);
        }

        @Test
        void login_shouldThrow401_whenPasswordDoesNotMatch() {
            when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(activeUser));
            when(passwordEncoder.matches(RAW_PASSWORD, HASHED_PASSWORD)).thenReturn(false);

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> authService.login(new LoginRequest(USERNAME, RAW_PASSWORD)));

            assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
            verify(jwtService, never()).generateToken(activeUser);
        }

        @Test
        void login_shouldThrow403_whenUserIsInactive() {
            User inactiveUser = buildUser(USER_ID, activeCompany, false);
            when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(inactiveUser));
            when(passwordEncoder.matches(RAW_PASSWORD, HASHED_PASSWORD)).thenReturn(true);

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> authService.login(new LoginRequest(USERNAME, RAW_PASSWORD)));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
            verify(jwtService, never()).generateToken(inactiveUser);
        }

        @Test
        void login_shouldThrow403_whenCompanyIsInactive() {
            Company inactiveCompany = buildCompany(COMPANY_ID, false);
            User userOfInactiveCompany = buildUser(USER_ID, inactiveCompany, true);
            when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(userOfInactiveCompany));
            when(passwordEncoder.matches(RAW_PASSWORD, HASHED_PASSWORD)).thenReturn(true);

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> authService.login(new LoginRequest(USERNAME, RAW_PASSWORD)));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
            verify(jwtService, never()).generateToken(userOfInactiveCompany);
        }
    }

    @Nested
    class GetCurrentUserTests {

        private final AuthenticatedUser principal = new AuthenticatedUser(USER_ID, COMPANY_ID, USERNAME, Role.ADMIN);

        @Test
        void getCurrentUser_shouldReturnAuthUserResponse_whenUserAndCompanyAreActive() {
            when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(activeUser));

            AuthUserResponse response = authService.getCurrentUser(principal);

            assertEquals(USER_ID, response.id());
            assertEquals("Admin MASVET", response.fullName());
            assertEquals(USERNAME, response.username());
            assertEquals(Role.ADMIN, response.role());
            assertEquals(COMPANY_ID, response.company().id());
            assertEquals("MASVET", response.company().name());
        }

        @Test
        void getCurrentUser_shouldThrow401_whenUserNotFound() {
            when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> authService.getCurrentUser(principal));

            assertEquals(HttpStatus.UNAUTHORIZED, ex.getStatusCode());
        }

        @Test
        void getCurrentUser_shouldThrow403_whenUserIsInactive() {
            User inactiveUser = buildUser(USER_ID, activeCompany, false);
            when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(inactiveUser));

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> authService.getCurrentUser(principal));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        }

        @Test
        void getCurrentUser_shouldThrow403_whenCompanyIsInactive() {
            Company inactiveCompany = buildCompany(COMPANY_ID, false);
            User userOfInactiveCompany = buildUser(USER_ID, inactiveCompany, true);
            when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(userOfInactiveCompany));

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> authService.getCurrentUser(principal));

            assertEquals(HttpStatus.FORBIDDEN, ex.getStatusCode());
        }
    }

    private Company buildCompany(Long id, boolean active) {
        Company company = new Company("MASVET", "vet-masvet", active);
        ReflectionTestUtils.setField(company, "id", id);
        return company;
    }

    private User buildUser(Long id, Company company, boolean active) {
        User user = new User(company, "Admin MASVET", USERNAME, HASHED_PASSWORD, Role.ADMIN, active);
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }
}
