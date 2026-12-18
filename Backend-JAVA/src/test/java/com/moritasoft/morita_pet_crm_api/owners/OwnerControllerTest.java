package com.moritasoft.morita_pet_crm_api.owners;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@WebMvcTest(controllers = OwnerController.class)
class OwnerControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockitoBean
        private OwnerService ownerService;

        private static final String BASE_URL = "/api/v1/owners";

        private static final Long OWNER_ID = 1L;
        private static final Long NON_EXISTENT_OWNER_ID = 999L;
        private static final String FULL_NAME = "Amalip";
        private static final String FULL_NAME_UPDATED = FULL_NAME + " UPDATED";
        private static final String PHONE_NUMBER = "+1234567890";
        private static final String EMAIL = "amalip@example.com";
        private static final String NOTES = "Some notes";
        private static final Instant CREATED_AT = Instant.parse("2026-01-10T10:00:00Z");
        private static final Instant LAST_VISITED = Instant.parse("2026-02-15T15:30:00Z");

        // #region CREATE

        @Test
        void create_shouldReturn201_whenRequestIsValid() throws Exception {
                // GIVEN
                OwnerResponse fakeResponse = buildFakeOwnerResponse();

                String requestBody = buildRequestBody(FULL_NAME);

                when(ownerService.createFromClinicVisit(any(CreateOwnerRequest.class)))
                                .thenReturn(fakeResponse);

                // WHEN & THEN
                mockMvc.perform(post(BASE_URL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(OWNER_ID))
                                .andExpect(jsonPath("$.fullName").value(FULL_NAME))
                                .andExpect(jsonPath("$.phoneNumber").value(PHONE_NUMBER))
                                .andExpect(jsonPath("$.email").value(EMAIL))
                                .andExpect(jsonPath("$.notes").value(NOTES))
                                .andExpect(jsonPath("$.createdAt").value(CREATED_AT.toString()))
                                .andExpect(jsonPath("$.lastVisited").value(LAST_VISITED.toString()));

                verify(ownerService).createFromClinicVisit(
                                new CreateOwnerRequest(FULL_NAME, PHONE_NUMBER, EMAIL, NOTES));

        }

        @Test
        void create_shouldReturn400WithFieldErrors_whenRequestIsInvalid() throws Exception {
                // GIVEN
                String invalidRequestBody = buildRequestBody("");

                // WHEN & THEN
                mockMvc.perform(post(BASE_URL)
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
                when(ownerService.createFromClinicVisit(any(CreateOwnerRequest.class)))
                                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT,
                                                ApiMessages.OWNER_PHONE_CONFLICT));

                String requestBody = buildRequestBody(FULL_NAME);

                // WHEN & THEN
                mockMvc.perform(post(BASE_URL)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody))
                                .andExpect(status().isConflict())
                                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                                .andExpect(jsonPath("$.detail").value(ApiMessages.OWNER_PHONE_CONFLICT));

                verify(ownerService)
                                .createFromClinicVisit(new CreateOwnerRequest(FULL_NAME, PHONE_NUMBER, EMAIL, NOTES));
        }

        // #endregion

        // #region FIND

        @Test
        void findAll_shouldReturn200_withNonEmptyList() throws Exception {
                // GIVEN
                OwnerResponse fakeOwner = buildFakeOwnerResponse();

                when(ownerService.findAll()).thenReturn(List.of(fakeOwner));

                // WHEN & THEN
                mockMvc.perform(get(BASE_URL)
                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(1))
                                .andExpect(jsonPath("$[0].id").value(OWNER_ID))
                                .andExpect(jsonPath("$[0].fullName").value(FULL_NAME))
                                .andExpect(jsonPath("$[0].phoneNumber").value(PHONE_NUMBER))
                                .andExpect(jsonPath("$[0].email").value(EMAIL))
                                .andExpect(jsonPath("$[0].notes").value(NOTES))
                                .andExpect(jsonPath("$[0].createdAt").value(CREATED_AT.toString()))
                                .andExpect(jsonPath("$[0].lastVisited").value(LAST_VISITED.toString()));

                verify(ownerService).findAll();
        }

        @Test
        void findAll_shouldReturn200_withEmptyList() throws Exception {
                // GIVEN
                when(ownerService.findAll()).thenReturn(List.of());

                // WHEN & THEN
                mockMvc.perform(get(BASE_URL)
                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(0));

                verify(ownerService).findAll();
        }

        @Test
        void findByPhoneNumber_shouldReturn200() throws Exception {
                // GIVEN
                OwnerResponse fakeResponse = buildFakeOwnerResponse();

                when(ownerService.findOwnerByPhoneNumber(anyString())).thenReturn(fakeResponse);

                // WHEN & THEN
                mockMvc.perform(get(BASE_URL)
                                .param("phoneNumber", PHONE_NUMBER)
                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(OWNER_ID))
                                .andExpect(jsonPath("$.fullName").value(FULL_NAME))
                                .andExpect(jsonPath("$.phoneNumber").value(PHONE_NUMBER))
                                .andExpect(jsonPath("$.email").value(EMAIL))
                                .andExpect(jsonPath("$.notes").value(NOTES))
                                .andExpect(jsonPath("$.createdAt").value(CREATED_AT.toString()))
                                .andExpect(jsonPath("$.lastVisited").value(LAST_VISITED.toString()));

                verify(ownerService).findOwnerByPhoneNumber(PHONE_NUMBER);
        }

        @Test
        void findByPhoneNumber_shouldReturn404() throws Exception {
                // GIVEN
                when(ownerService.findOwnerByPhoneNumber(anyString())).thenThrow(new ResponseStatusException(
                                HttpStatus.NOT_FOUND, ApiMessages.OWNER_NOT_FOUND_BY_PHONE));

                // WHEN & THEN
                mockMvc.perform(get(BASE_URL)
                                .param("phoneNumber", PHONE_NUMBER)
                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                                .andExpect(jsonPath("$.detail").value(ApiMessages.OWNER_NOT_FOUND_BY_PHONE))
                                .andExpect(status().isNotFound());

                verify(ownerService).findOwnerByPhoneNumber(PHONE_NUMBER);
        }

        // #endregion

        // #region UPDATE

        @Test
        void update_shouldReturn200() throws Exception {
                // GIVEN
                String updateOwnerRequest = buildRequestBody(FULL_NAME_UPDATED);

                OwnerResponse updatedOwner = buildFakeOwnerResponse(FULL_NAME_UPDATED);

                when(ownerService.update(anyLong(), any(UpdateOwnerRequest.class)))
                                .thenReturn(updatedOwner);

                // WHEN & THEN
                mockMvc.perform(put(BASE_URL + "/{id}", OWNER_ID)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(updateOwnerRequest))
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(OWNER_ID))
                                .andExpect(jsonPath("$.fullName").value(FULL_NAME_UPDATED));

                verify(ownerService).update(OWNER_ID, buildUpdateOwnerRequest());

        }

        @Test
        void update_shouldReturn400_whenMissingFullName() throws Exception {
                // GIVEN
                String updateOwnerRequest = buildRequestBody("");

                // WHEN & THEN
                mockMvc.perform(put(BASE_URL + "/{id}", OWNER_ID)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(updateOwnerRequest))
                                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                                .andExpect(jsonPath("$.detail").value(ApiMessages.VALIDATION_ERROR))
                                .andExpect(status().isBadRequest());

                verifyNoInteractions(ownerService);
        }

        @Test
        void update_shouldReturn404_whenWrongOwnerId() throws Exception {
                // GIVEN
                String updateOwnerRequest = buildRequestBody(FULL_NAME_UPDATED);

                when(ownerService.update(anyLong(), any(UpdateOwnerRequest.class))).thenThrow(
                                new ResponseStatusException(HttpStatus.NOT_FOUND, ApiMessages.OWNER_NOT_FOUND));

                // WHEN & THEN
                mockMvc.perform(put(BASE_URL + "/{id}", NON_EXISTENT_OWNER_ID)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(updateOwnerRequest))
                                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                                .andExpect(jsonPath("$.detail").value(ApiMessages.OWNER_NOT_FOUND))
                                .andExpect(status().isNotFound());

                verify(ownerService).update(NON_EXISTENT_OWNER_ID, buildUpdateOwnerRequest());
        }

        @Test
        void update_shouldReturn409_whenAnotherOwnerHasSamePhoneNumber() throws Exception {
                // GIVEN
                String updateOwnerRequest = buildRequestBody(FULL_NAME_UPDATED);

                when(ownerService.update(anyLong(), any(UpdateOwnerRequest.class)))
                                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT,
                                                ApiMessages.OWNER_PHONE_CONFLICT_ON_UPDATE));

                // WHEN & THEN
                mockMvc.perform(put(BASE_URL + "/{id}", OWNER_ID)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(updateOwnerRequest))
                                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                                .andExpect(jsonPath("$.detail").value(ApiMessages.OWNER_PHONE_CONFLICT_ON_UPDATE))
                                .andExpect(status().isConflict());

                verify(ownerService).update(OWNER_ID, buildUpdateOwnerRequest());
        }

        // #endregion

        // #region PATCH

        @Test
        void markVisited_shouldReturn200() throws Exception {
                // GIVEN
                when(ownerService.markVisited(anyLong())).thenReturn(buildFakeOwnerResponse());

                // WHEN & THEN
                mockMvc.perform(patch(BASE_URL + "/{id}/visit", OWNER_ID)
                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.lastVisited").value(LAST_VISITED.toString()));

                verify(ownerService).markVisited(OWNER_ID);
        }

        @Test
        void markVisited_shouldReturn404() throws Exception {
                // GIVEN
                when(ownerService.markVisited(anyLong())).thenThrow(
                                new ResponseStatusException(HttpStatus.NOT_FOUND, ApiMessages.OWNER_NOT_FOUND));

                // WHEN & THEN
                mockMvc.perform(patch(BASE_URL + "/{id}/visit", NON_EXISTENT_OWNER_ID)
                                .accept(MediaType.APPLICATION_JSON))
                                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                                .andExpect(jsonPath("$.detail").value(ApiMessages.OWNER_NOT_FOUND))
                                .andExpect(status().isNotFound());

                verify(ownerService).markVisited(NON_EXISTENT_OWNER_ID);
        }

        // #endregion

        // #region BUILDER

        private OwnerResponse buildFakeOwnerResponse() {
                return buildFakeOwnerResponse(FULL_NAME);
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

        // #endregion

}
