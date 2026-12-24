package com.moritasoft.morita_pet_crm_api.auth;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.COMPANY_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.COMPANY_NAME;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.COMPANY_LOGO;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.COMPANY_SLUG;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.JWT_EXPIRATION_MS;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PRIMARY_COLOR;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.RAW_PASSWORD;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.SECONDARY_COLOR;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.USER_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.USERNAME;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.USER_FULL_NAME;
import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.BEARER_PREFIX;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import com.moritasoft.morita_pet_crm_api.TestFixtures;
import com.moritasoft.morita_pet_crm_api.users.Role;
import com.moritasoft.morita_pet_crm_api.users.UserRepository;
import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;

import static com.moritasoft.morita_pet_crm_api.auth.TestSecurityUtils.authenticatedUser;

@WebMvcTest(controllers = AuthController.class)
@Import(SecurityConfig.class)
class AuthControllerTest {

    private static final String LOGIN_URL = "/api/v1/auth/login";
    private static final String ME_URL = "/api/v1/auth/me";
    private static final String WRONG_PASSWORD = "wrong-password";
    private static final String JWT_TOKEN = "jwt.token.here";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Nested
    class LoginTests {

        @Test
        void login_shouldReturn200WithTokenAndUser_whenCredentialsAreValid() throws Exception {
            // GIVEN
            LoginResponse response = new LoginResponse(
                    JWT_TOKEN,
                    BEARER_PREFIX.trim(),
                    JWT_EXPIRATION_MS / 1_000,
                    buildAuthUserResponse());
            LoginRequest request = new LoginRequest(USERNAME, RAW_PASSWORD);
            when(authService.login(request)).thenReturn(response);

            // WHEN & THEN
            mockMvc.perform(post(LOGIN_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(buildLoginRequestBody(USERNAME, RAW_PASSWORD)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.accessToken").value(JWT_TOKEN))
                    .andExpect(jsonPath("$.tokenType").value(BEARER_PREFIX.trim()))
                    .andExpect(jsonPath("$.expiresIn").value(JWT_EXPIRATION_MS / 1_000))
                    .andExpect(jsonPath("$.user.username").value(USERNAME))
                    .andExpect(jsonPath("$.user.role").value(Role.ADMIN.name()))
                    .andExpect(jsonPath("$.user.company.name").value(COMPANY_NAME));

            verify(authService).login(request);
        }

        @Test
        void login_shouldReturn400_whenRequestBodyHasBlankFields() throws Exception {
            // WHEN & THEN
            mockMvc.perform(post(LOGIN_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(buildLoginRequestBody("", "   ")))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.VALIDATION_ERROR))
                    .andExpect(jsonPath("$.errors.username").value(ApiMessages.USERNAME_REQUIRED))
                    .andExpect(jsonPath("$.errors.password").value(ApiMessages.PASSWORD_REQUIRED));

            verifyNoInteractions(authService);
        }

        @Test
        void login_shouldReturn400_whenFieldsExceedMaximumLength() throws Exception {
            // WHEN & THEN
            mockMvc.perform(post(LOGIN_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(buildLoginRequestBody("a".repeat(61), "p".repeat(73))))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.VALIDATION_ERROR))
                    .andExpect(jsonPath("$.errors.username").value(ApiMessages.USERNAME_TOO_LONG))
                    .andExpect(jsonPath("$.errors.password").value(ApiMessages.PASSWORD_TOO_LONG));

            verifyNoInteractions(authService);
        }

        @Test
        void login_shouldReturn401_whenCredentialsAreInvalid() throws Exception {
            // GIVEN
            when(authService.login(any(LoginRequest.class)))
                    .thenThrow(new ResponseStatusException(
                            HttpStatus.UNAUTHORIZED,
                            ApiMessages.INVALID_CREDENTIALS));

            // WHEN & THEN
            mockMvc.perform(post(LOGIN_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(buildLoginRequestBody(USERNAME, WRONG_PASSWORD)))
                    .andExpect(status().isUnauthorized())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.INVALID_CREDENTIALS));

            verify(authService).login(new LoginRequest(USERNAME, WRONG_PASSWORD));
        }

        @Test
        void login_shouldReturn403_whenAccountOrCompanyIsInactive() throws Exception {
            // GIVEN
            when(authService.login(any(LoginRequest.class)))
                    .thenThrow(new ResponseStatusException(
                            HttpStatus.FORBIDDEN,
                            ApiMessages.ACCOUNT_OR_COMPANY_INACTIVE));

            // WHEN & THEN
            mockMvc.perform(post(LOGIN_URL)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(buildLoginRequestBody(USERNAME, RAW_PASSWORD)))
                    .andExpect(status().isForbidden())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.ACCOUNT_OR_COMPANY_INACTIVE));

            verify(authService).login(new LoginRequest(USERNAME, RAW_PASSWORD));
        }
    }

    @Nested
    class MeTests {

        @Test
        void me_shouldReturn401ProblemDetail_whenUnauthenticated() throws Exception {
            // WHEN & THEN
            mockMvc.perform(get(ME_URL))
                    .andExpect(status().isUnauthorized())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.status").value(401))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.AUTHENTICATION_REQUIRED));

            verifyNoInteractions(authService);
        }

        @Test
        void me_shouldReturn200WithCurrentUser_whenAuthenticated() throws Exception {
            // GIVEN
            AuthenticatedUser principal =
                    new AuthenticatedUser(USER_ID, COMPANY_ID, USERNAME, Role.ADMIN);

            when(authService.getCurrentUser(principal)).thenReturn(buildAuthUserResponse());

            // WHEN & THEN
            mockMvc.perform(get(ME_URL)
                    .with(authenticatedUser(USER_ID, COMPANY_ID, USERNAME, Role.ADMIN)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(USER_ID))
                    .andExpect(jsonPath("$.username").value(USERNAME))
                    .andExpect(jsonPath("$.role").value(Role.ADMIN.name()))
                    .andExpect(jsonPath("$.company.id").value(COMPANY_ID))
                    .andExpect(jsonPath("$.company.name").value(COMPANY_NAME));

            verify(authService).getCurrentUser(principal);
        }
    }

    private CompanySummaryResponse buildCompanySummaryResponse() {
        return new CompanySummaryResponse(
                COMPANY_ID, COMPANY_NAME, COMPANY_SLUG,
                COMPANY_LOGO, PRIMARY_COLOR, SECONDARY_COLOR);
    }

    private AuthUserResponse buildAuthUserResponse() {
        return new AuthUserResponse(
                USER_ID, USER_FULL_NAME, USERNAME, Role.ADMIN, buildCompanySummaryResponse());
    }

    private String buildLoginRequestBody(String username, String password) {
        return """
                {
                  "username": "%s",
                  "password": "%s"
                }
                """.formatted(username, password);
    }
}
