package com.moritasoft.morita_pet_crm_api.auth;

import static com.moritasoft.morita_pet_crm_api.TestFixtures.COMPANY_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.HASHED_PASSWORD;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.JWT_EXPIRATION_MS;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.RAW_PASSWORD;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.USER_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.USERNAME;
import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.BEARER_PREFIX;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import com.moritasoft.morita_pet_crm_api.TestFixtures;
import com.moritasoft.morita_pet_crm_api.companies.Company;
import com.moritasoft.morita_pet_crm_api.users.Role;
import com.moritasoft.morita_pet_crm_api.users.User;
import com.moritasoft.morita_pet_crm_api.users.UserRepository;
import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final String JWT_TOKEN = "mocked.jwt.token";

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Nested
    class LoginTests {

        @Test
        void login_shouldReturnLoginResponse_whenCredentialsAreValid() {
            // GIVEN
            Company activeCompany = TestFixtures.activeCompany();
            User activeUser = TestFixtures.activeUser(activeCompany);
            when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(activeUser));
            when(passwordEncoder.matches(RAW_PASSWORD, HASHED_PASSWORD)).thenReturn(true);
            when(jwtService.generateToken(activeUser)).thenReturn(JWT_TOKEN);
            when(jwtService.getExpirationMs()).thenReturn(JWT_EXPIRATION_MS);

            // WHEN
            LoginResponse response = authService.login(new LoginRequest("  " + USERNAME + "  ", RAW_PASSWORD));

            // THEN
            assertThat(response.accessToken()).isEqualTo(JWT_TOKEN);
            assertThat(response.tokenType()).isEqualTo(BEARER_PREFIX.trim());
            assertThat(response.expiresIn()).isEqualTo(JWT_EXPIRATION_MS / 1000);
            assertThat(response.user().id()).isEqualTo(USER_ID);
            assertThat(response.user().username()).isEqualTo(USERNAME);
            assertThat(response.user().role()).isEqualTo(Role.ADMIN);
            assertThat(response.user().company().id()).isEqualTo(COMPANY_ID);
            assertThat(response.user().company().name()).isEqualTo(TestFixtures.COMPANY_NAME);

            verify(userRepository).findByUsername(USERNAME);
            verify(jwtService).generateToken(activeUser);
        }

        @Test
        void login_shouldThrow401_whenUserDoesNotExist() {
            // GIVEN
            when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.empty());

            // WHEN & THEN
            assertThatThrownBy(() -> authService.login(new LoginRequest(USERNAME, RAW_PASSWORD)))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.INVALID_CREDENTIALS);
                    });

            verify(passwordEncoder, never()).matches(any(), any());
            verify(jwtService, never()).generateToken(any());
        }

        @Test
        void login_shouldThrow401_whenPasswordDoesNotMatch() {
            // GIVEN
            User activeUser = TestFixtures.activeUser(TestFixtures.activeCompany());
            when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(activeUser));
            when(passwordEncoder.matches(RAW_PASSWORD, HASHED_PASSWORD)).thenReturn(false);

            // WHEN & THEN
            assertThatThrownBy(() -> authService.login(new LoginRequest(USERNAME, RAW_PASSWORD)))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.INVALID_CREDENTIALS);
                    });

            verify(jwtService, never()).generateToken(any());
        }

        @Test
        void login_shouldThrow403_whenUserIsInactive() {
            // GIVEN
            User inactiveUser = TestFixtures.user(
                    USER_ID, TestFixtures.activeCompany(), false);
            when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(inactiveUser));
            when(passwordEncoder.matches(RAW_PASSWORD, HASHED_PASSWORD)).thenReturn(true);

            // WHEN & THEN
            assertThatThrownBy(() -> authService.login(new LoginRequest(USERNAME, RAW_PASSWORD)))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.ACCOUNT_OR_COMPANY_INACTIVE);
                    });

            verify(jwtService, never()).generateToken(any());
        }

        @Test
        void login_shouldThrow403_whenCompanyIsInactive() {
            // GIVEN
            Company inactiveCompany = TestFixtures.company(COMPANY_ID, false);
            User userOfInactiveCompany = TestFixtures.user(USER_ID, inactiveCompany, true);
            when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(userOfInactiveCompany));
            when(passwordEncoder.matches(RAW_PASSWORD, HASHED_PASSWORD)).thenReturn(true);

            // WHEN & THEN
            assertThatThrownBy(() -> authService.login(new LoginRequest(USERNAME, RAW_PASSWORD)))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.ACCOUNT_OR_COMPANY_INACTIVE);
                    });

            verify(jwtService, never()).generateToken(any());
        }
    }

    @Nested
    class GetCurrentUserTests {

        private final AuthenticatedUser principal = new AuthenticatedUser(USER_ID, COMPANY_ID, USERNAME, Role.ADMIN);

        @Test
        void getCurrentUser_shouldReturnAuthUserResponse_whenUserAndCompanyAreActive() {
            // GIVEN
            User activeUser = TestFixtures.activeUser(TestFixtures.activeCompany());
            when(userRepository.findWithCompanyById(USER_ID)).thenReturn(Optional.of(activeUser));

            // WHEN
            AuthUserResponse response = authService.getCurrentUser(principal);

            // THEN
            assertThat(response.id()).isEqualTo(USER_ID);
            assertThat(response.fullName()).isEqualTo(TestFixtures.USER_FULL_NAME);
            assertThat(response.username()).isEqualTo(USERNAME);
            assertThat(response.role()).isEqualTo(Role.ADMIN);
            assertThat(response.company().id()).isEqualTo(COMPANY_ID);
            assertThat(response.company().name()).isEqualTo(TestFixtures.COMPANY_NAME);

            verify(userRepository).findWithCompanyById(USER_ID);
        }

        @Test
        void getCurrentUser_shouldThrow401_whenUserNotFound() {
            // GIVEN
            when(userRepository.findWithCompanyById(USER_ID)).thenReturn(Optional.empty());

            // WHEN & THEN
            assertThatThrownBy(() -> authService.getCurrentUser(principal))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.INVALID_CREDENTIALS);
                    });

            verify(userRepository).findWithCompanyById(USER_ID);
        }

        @Test
        void getCurrentUser_shouldThrow403_whenUserIsInactive() {
            // GIVEN
            User inactiveUser = TestFixtures.user(
                    USER_ID, TestFixtures.activeCompany(), false);
            when(userRepository.findWithCompanyById(USER_ID)).thenReturn(Optional.of(inactiveUser));

            // WHEN & THEN
            assertThatThrownBy(() -> authService.getCurrentUser(principal))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.ACCOUNT_OR_COMPANY_INACTIVE);
                    });

            verify(userRepository).findWithCompanyById(USER_ID);
        }

        @Test
        void getCurrentUser_shouldThrow403_whenCompanyIsInactive() {
            // GIVEN
            Company inactiveCompany = TestFixtures.company(COMPANY_ID, false);
            User userOfInactiveCompany = TestFixtures.user(USER_ID, inactiveCompany, true);
            when(userRepository.findWithCompanyById(USER_ID)).thenReturn(Optional.of(userOfInactiveCompany));

            // WHEN & THEN
            assertThatThrownBy(() -> authService.getCurrentUser(principal))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.ACCOUNT_OR_COMPANY_INACTIVE);
                    });

            verify(userRepository).findWithCompanyById(USER_ID);
        }
    }

}
