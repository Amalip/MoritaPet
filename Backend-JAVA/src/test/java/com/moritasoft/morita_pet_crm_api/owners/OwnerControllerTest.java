package com.moritasoft.morita_pet_crm_api.owners;

import static com.moritasoft.morita_pet_crm_api.auth.TestSecurityUtils.authenticatedUser;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.COMPANY_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.EMAIL;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.LAST_VISITED;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.NOTES;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.OWNER_FULL_NAME;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.OWNER_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PHONE_NUMBER;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import com.moritasoft.morita_pet_crm_api.auth.JwtService;
import com.moritasoft.morita_pet_crm_api.auth.SecurityConfig;
import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;

@WebMvcTest(controllers = OwnerController.class)
@Import(SecurityConfig.class)
class OwnerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OwnerService ownerService;

    @MockitoBean
    private JwtService jwtService;

    private static final String BASE_URL = "/api/v1/owners";

    private static final Long NON_EXISTENT_OWNER_ID = 999L;
    private static final String FULL_NAME_UPDATED = OWNER_FULL_NAME + " UPDATED";
    private static final Instant CREATED_AT = Instant.parse("2026-01-10T10:00:00Z");

    @Nested
    class SecurityTests {

        @Test
        void findAll_shouldReturn401_whenUnauthenticated() throws Exception {
            // WHEN & THEN
            mockMvc.perform(get(BASE_URL)
                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.AUTHENTICATION_REQUIRED));

            verifyNoInteractions(ownerService);
        }

    }

    @Nested
    class CreateTests {

        @Test
        void create_shouldReturn201_whenRequestIsValid() throws Exception {
            // GIVEN
            OwnerResponse fakeResponse = buildFakeOwnerResponse();
            String requestBody = buildRequestBody(OWNER_FULL_NAME);

            when(ownerService.createFromClinicVisit(anyLong(), any(CreateOwnerRequest.class)))
                    .thenReturn(fakeResponse);

            // WHEN & THEN
            mockMvc.perform(post(BASE_URL)
                    .with(authenticatedUser(COMPANY_ID))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(OWNER_ID))
                    .andExpect(jsonPath("$.fullName").value(OWNER_FULL_NAME))
                    .andExpect(jsonPath("$.phoneNumber").value(PHONE_NUMBER))
                    .andExpect(jsonPath("$.email").value(EMAIL))
                    .andExpect(jsonPath("$.notes").value(NOTES))
                    .andExpect(jsonPath("$.createdAt").value(CREATED_AT.toString()))
                    .andExpect(jsonPath("$.lastVisited").value(LAST_VISITED.toString()));

            verify(ownerService).createFromClinicVisit(
                    COMPANY_ID,
                    new CreateOwnerRequest(OWNER_FULL_NAME, PHONE_NUMBER, EMAIL, NOTES));
        }

        @Test
        void create_shouldReturn400WithFieldErrors_whenRequestIsInvalid() throws Exception {
            // GIVEN
            String invalidRequestBody = buildRequestBody("");

            // WHEN & THEN
            mockMvc.perform(post(BASE_URL)
                    .with(authenticatedUser(COMPANY_ID))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(invalidRequestBody))
                    .andExpect(status().isBadRequest())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.VALIDATION_ERROR))
                    .andExpect(jsonPath("$.errors.fullName").value(ApiMessages.OWNER_FULL_NAME_REQUIRED));

            verifyNoInteractions(ownerService);
        }

        @Test
        void create_shouldReturn409_whenServiceThrowsResponseStatusException() throws Exception {
            // GIVEN
            when(ownerService.createFromClinicVisit(anyLong(), any(CreateOwnerRequest.class)))
                    .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, ApiMessages.OWNER_PHONE_CONFLICT));

            String requestBody = buildRequestBody(OWNER_FULL_NAME);

            // WHEN & THEN
            mockMvc.perform(post(BASE_URL)
                    .with(authenticatedUser(COMPANY_ID))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(status().isConflict())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.OWNER_PHONE_CONFLICT));

            verify(ownerService).createFromClinicVisit(
                    COMPANY_ID,
                    new CreateOwnerRequest(OWNER_FULL_NAME, PHONE_NUMBER, EMAIL, NOTES));
        }

    }

    @Nested
    class FindTests {

        @Test
        void findAll_shouldReturn200_withNonEmptyList() throws Exception {
            // GIVEN
            OwnerResponse fakeOwner = buildFakeOwnerResponse();

            when(ownerService.findAll(COMPANY_ID)).thenReturn(List.of(fakeOwner));

            // WHEN & THEN
            mockMvc.perform(get(BASE_URL)
                    .with(authenticatedUser(COMPANY_ID))
                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(1))
                    .andExpect(jsonPath("$[0].id").value(OWNER_ID))
                    .andExpect(jsonPath("$[0].fullName").value(OWNER_FULL_NAME))
                    .andExpect(jsonPath("$[0].phoneNumber").value(PHONE_NUMBER))
                    .andExpect(jsonPath("$[0].email").value(EMAIL))
                    .andExpect(jsonPath("$[0].notes").value(NOTES))
                    .andExpect(jsonPath("$[0].createdAt").value(CREATED_AT.toString()))
                    .andExpect(jsonPath("$[0].lastVisited").value(LAST_VISITED.toString()));

            verify(ownerService).findAll(COMPANY_ID);
        }

        @Test
        void findAll_shouldReturn200_withEmptyList() throws Exception {
            // GIVEN
            when(ownerService.findAll(COMPANY_ID)).thenReturn(List.of());

            // WHEN & THEN
            mockMvc.perform(get(BASE_URL)
                    .with(authenticatedUser(COMPANY_ID))
                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(0));

            verify(ownerService).findAll(COMPANY_ID);
        }

        @Test
        void findByPhoneNumber_shouldReturn200() throws Exception {
            // GIVEN
            OwnerResponse fakeResponse = buildFakeOwnerResponse();

            when(ownerService.findByPhoneNumber(anyLong(), anyString())).thenReturn(fakeResponse);

            // WHEN & THEN
            mockMvc.perform(get(BASE_URL)
                    .with(authenticatedUser(COMPANY_ID))
                    .param("phoneNumber", PHONE_NUMBER)
                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(OWNER_ID))
                    .andExpect(jsonPath("$.fullName").value(OWNER_FULL_NAME))
                    .andExpect(jsonPath("$.phoneNumber").value(PHONE_NUMBER))
                    .andExpect(jsonPath("$.email").value(EMAIL))
                    .andExpect(jsonPath("$.notes").value(NOTES))
                    .andExpect(jsonPath("$.createdAt").value(CREATED_AT.toString()))
                    .andExpect(jsonPath("$.lastVisited").value(LAST_VISITED.toString()));

            verify(ownerService).findByPhoneNumber(COMPANY_ID, PHONE_NUMBER);
        }

        @Test
        void findByPhoneNumber_shouldReturn404() throws Exception {
            // GIVEN
            when(ownerService.findByPhoneNumber(anyLong(), anyString()))
                    .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, ApiMessages.OWNER_NOT_FOUND_BY_PHONE));

            // WHEN & THEN
            mockMvc.perform(get(BASE_URL)
                    .with(authenticatedUser(COMPANY_ID))
                    .param("phoneNumber", PHONE_NUMBER)
                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.OWNER_NOT_FOUND_BY_PHONE))
                    .andExpect(status().isNotFound());

            verify(ownerService).findByPhoneNumber(COMPANY_ID, PHONE_NUMBER);
        }

    }

    @Nested
    class UpdateTests {

        @Test
        void update_shouldReturn200() throws Exception {
            // GIVEN
            String updateOwnerRequest = buildRequestBody(FULL_NAME_UPDATED);
            OwnerResponse updatedOwner = buildFakeOwnerResponse(FULL_NAME_UPDATED);

            when(ownerService.update(anyLong(), anyLong(), any(UpdateOwnerRequest.class)))
                    .thenReturn(updatedOwner);

            // WHEN & THEN
            mockMvc.perform(put(BASE_URL + "/{id}", OWNER_ID)
                    .with(authenticatedUser(COMPANY_ID))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(updateOwnerRequest))
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(OWNER_ID))
                    .andExpect(jsonPath("$.fullName").value(FULL_NAME_UPDATED));

            verify(ownerService).update(COMPANY_ID, OWNER_ID, buildUpdateOwnerRequest());
        }

        @Test
        void update_shouldReturn400_whenMissingFullName() throws Exception {
            // GIVEN
            String updateOwnerRequest = buildRequestBody("");

            // WHEN & THEN
            mockMvc.perform(put(BASE_URL + "/{id}", OWNER_ID)
                    .with(authenticatedUser(COMPANY_ID))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(updateOwnerRequest))
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.detail").value(ApiMessages.VALIDATION_ERROR))
                    .andExpect(jsonPath("$.errors.fullName").value(ApiMessages.OWNER_FULL_NAME_REQUIRED));

            verifyNoInteractions(ownerService);
        }

        @Test
        void update_shouldReturn404_whenWrongOwnerId() throws Exception {
            // GIVEN
            String updateOwnerRequest = buildRequestBody(FULL_NAME_UPDATED);

            when(ownerService.update(anyLong(), anyLong(), any(UpdateOwnerRequest.class)))
                    .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, ApiMessages.OWNER_NOT_FOUND));

            // WHEN & THEN
            mockMvc.perform(put(BASE_URL + "/{id}", NON_EXISTENT_OWNER_ID)
                    .with(authenticatedUser(COMPANY_ID))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(updateOwnerRequest))
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.OWNER_NOT_FOUND))
                    .andExpect(status().isNotFound());

            verify(ownerService).update(COMPANY_ID, NON_EXISTENT_OWNER_ID, buildUpdateOwnerRequest());
        }

        @Test
        void update_shouldReturn409_whenAnotherOwnerHasSamePhoneNumber() throws Exception {
            // GIVEN
            String updateOwnerRequest = buildRequestBody(FULL_NAME_UPDATED);

            when(ownerService.update(anyLong(), anyLong(), any(UpdateOwnerRequest.class)))
                    .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT,
                            ApiMessages.OWNER_PHONE_CONFLICT_ON_UPDATE));

            // WHEN & THEN
            mockMvc.perform(put(BASE_URL + "/{id}", OWNER_ID)
                    .with(authenticatedUser(COMPANY_ID))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(updateOwnerRequest))
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.OWNER_PHONE_CONFLICT_ON_UPDATE))
                    .andExpect(status().isConflict());

            verify(ownerService).update(COMPANY_ID, OWNER_ID, buildUpdateOwnerRequest());
        }

    }

    @Nested
    class MarkVisitedTests {

        @Test
        void markVisited_shouldReturn200() throws Exception {
            // GIVEN
            when(ownerService.markVisited(anyLong(), anyLong())).thenReturn(buildFakeOwnerResponse());

            // WHEN & THEN
            mockMvc.perform(patch(BASE_URL + "/{id}/visit", OWNER_ID)
                    .with(authenticatedUser(COMPANY_ID))
                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.lastVisited").value(LAST_VISITED.toString()));

            verify(ownerService).markVisited(COMPANY_ID, OWNER_ID);
        }

        @Test
        void markVisited_shouldReturn404() throws Exception {
            // GIVEN
            when(ownerService.markVisited(anyLong(), anyLong()))
                    .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, ApiMessages.OWNER_NOT_FOUND));

            // WHEN & THEN
            mockMvc.perform(patch(BASE_URL + "/{id}/visit", NON_EXISTENT_OWNER_ID)
                    .with(authenticatedUser(COMPANY_ID))
                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.OWNER_NOT_FOUND))
                    .andExpect(status().isNotFound());

            verify(ownerService).markVisited(COMPANY_ID, NON_EXISTENT_OWNER_ID);
        }

    }

    private OwnerResponse buildFakeOwnerResponse() {
        return buildFakeOwnerResponse(OWNER_FULL_NAME);
    }

    private OwnerResponse buildFakeOwnerResponse(String fullName) {
        return new OwnerResponse(
                OWNER_ID,
                fullName,
                PHONE_NUMBER,
                EMAIL,
                NOTES,
                CREATED_AT,
                LAST_VISITED);
    }

    private String buildRequestBody(String fullName) {
        return """
                {
                    "fullName": "%s",
                    "phoneNumber": "%s",
                    "email": "%s",
                    "notes": "%s"
                }
                """.formatted(fullName, PHONE_NUMBER, EMAIL, NOTES);
    }

    private UpdateOwnerRequest buildUpdateOwnerRequest() {
        return new UpdateOwnerRequest(FULL_NAME_UPDATED, PHONE_NUMBER, EMAIL, NOTES);
    }

}
