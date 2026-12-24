package com.moritasoft.morita_pet_crm_api.users;

import static com.moritasoft.morita_pet_crm_api.TestFixtures.COMPANY_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.CREATED_AT_PROPERTY;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PAGE_NUMBER;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PAGE_SIZE;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PAGE_TOTAL_ELEMENTS;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PAGE_TOTAL_PAGES;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.USER_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.USERNAME;
import static com.moritasoft.morita_pet_crm_api.auth.TestSecurityUtils.authenticatedUser;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.moritasoft.morita_pet_crm_api.TestFixtures;
import com.moritasoft.morita_pet_crm_api.auth.JwtService;
import com.moritasoft.morita_pet_crm_api.auth.SecurityConfig;
import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;
import com.moritasoft.morita_pet_crm_api.utils.PagedResponse;

@WebMvcTest(controllers = UserController.class)
@Import(SecurityConfig.class)
class UserControllerTest {

    private static final String BASE_URL = "/api/v1/users";
    private static final Pageable EXPECTED_PAGEABLE =
            PageRequest.of(PAGE_NUMBER, PAGE_SIZE,
                    Sort.by(Sort.Direction.ASC, CREATED_AT_PROPERTY));

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @Nested
    class SecurityTests {

        @Test
        void listUsers_shouldReturn401_whenUnauthenticated() throws Exception {
            // WHEN & THEN
            mockMvc.perform(get(BASE_URL))
                    .andExpect(status().isUnauthorized())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.AUTHENTICATION_REQUIRED));

            verifyNoInteractions(userService);
        }

        @Test
        void listUsers_shouldReturn403_whenRoleIsStaff() throws Exception {
            // WHEN & THEN
            mockMvc.perform(get(BASE_URL)
                    .with(authenticatedUser(USER_ID, COMPANY_ID, USERNAME, Role.STAFF)))
                    .andExpect(status().isForbidden())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.ACCESS_DENIED));

            verifyNoInteractions(userService);
        }
    }

    @Nested
    class ListUsersTests {

        @Test
        void listUsers_shouldReturn200_withUsersList_whenRoleIsAdmin() throws Exception {
            // GIVEN
            UserResponse response = buildUserResponse();
            when(userService.listByCompany(COMPANY_ID, EXPECTED_PAGEABLE))
                    .thenReturn(PagedResponse.from(
                            new PageImpl<>(List.of(response), EXPECTED_PAGEABLE,
                                    PAGE_TOTAL_ELEMENTS)));

            // WHEN & THEN
            mockMvc.perform(get(BASE_URL)
                    .with(authenticatedUser(USER_ID, COMPANY_ID, USERNAME, Role.ADMIN)))
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content.length()").value(PAGE_TOTAL_ELEMENTS))
                    .andExpect(jsonPath("$.content[0].id").value(USER_ID))
                    .andExpect(jsonPath("$.content[0].username").value(USERNAME))
                    .andExpect(jsonPath("$.content[0].role").value(Role.ADMIN.name()))
                    .andExpect(jsonPath("$.page").value(PAGE_NUMBER))
                    .andExpect(jsonPath("$.size").value(PAGE_SIZE))
                    .andExpect(jsonPath("$.totalElements").value(PAGE_TOTAL_ELEMENTS))
                    .andExpect(jsonPath("$.totalPages").value(PAGE_TOTAL_PAGES))
                    .andExpect(jsonPath("$.first").value(true))
                    .andExpect(jsonPath("$.last").value(true));

            verify(userService).listByCompany(COMPANY_ID, EXPECTED_PAGEABLE);
        }

        @Test
        void listUsers_shouldReturn200_withEmptyList_whenRoleIsAdmin() throws Exception {
            // GIVEN
            when(userService.listByCompany(COMPANY_ID, EXPECTED_PAGEABLE))
                    .thenReturn(PagedResponse.from(Page.empty(EXPECTED_PAGEABLE)));

            // WHEN & THEN
            mockMvc.perform(get(BASE_URL)
                    .with(authenticatedUser(USER_ID, COMPANY_ID, USERNAME, Role.ADMIN)))
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content.length()").value(0))
                    .andExpect(jsonPath("$.page").value(PAGE_NUMBER))
                    .andExpect(jsonPath("$.size").value(PAGE_SIZE))
                    .andExpect(jsonPath("$.totalElements").value(0))
                    .andExpect(jsonPath("$.totalPages").value(0))
                    .andExpect(jsonPath("$.first").value(true))
                    .andExpect(jsonPath("$.last").value(true));

            verify(userService).listByCompany(COMPANY_ID, EXPECTED_PAGEABLE);
        }

        @Test
        void listUsers_shouldReturn200_whenRoleIsSuperAdmin() throws Exception {
            // GIVEN
            when(userService.listByCompany(COMPANY_ID, EXPECTED_PAGEABLE))
                    .thenReturn(PagedResponse.from(
                            new PageImpl<>(List.of(buildUserResponse()), EXPECTED_PAGEABLE,
                                    PAGE_TOTAL_ELEMENTS)));

            // WHEN & THEN
            mockMvc.perform(get(BASE_URL)
                    .with(authenticatedUser(
                            USER_ID, COMPANY_ID, USERNAME, Role.SUPER_ADMIN)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content.length()").value(PAGE_TOTAL_ELEMENTS));

            verify(userService).listByCompany(COMPANY_ID, EXPECTED_PAGEABLE);
        }
    }

    private UserResponse buildUserResponse() {
        return UserResponse.from(TestFixtures.activeUser(TestFixtures.activeCompany()));
    }

}
