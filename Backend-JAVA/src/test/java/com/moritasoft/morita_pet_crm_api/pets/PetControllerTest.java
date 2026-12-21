package com.moritasoft.morita_pet_crm_api.pets;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.time.Instant;
import java.time.LocalDate;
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

@WebMvcTest(controllers = PetController.class)
class PetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PetService petService;

    private static final String BASE_URL = "/api/v1/pets";

    private static final Long PET_ID = 10L;
    private static final Long NON_EXISTENT_PET_ID = 999L;
    private static final Long OWNER_ID = 1L;
    private static final Long NON_EXISTENT_OWNER_ID = 999L;
    private static final String PET_NAME = "Morita";
    private static final String UPDATE_PET_NAME = "Maya";
    private static final String SPECIES = "Dog";
    private static final String BREED = "Yorkie";
    private static final LocalDate BIRTH_DATE = LocalDate.parse("2026-05-22");
    private static final Instant CREATED_AT = Instant.parse("2026-12-21T11:30:00Z");

    // #region CREATE

    @Test
    void create_shouldReturn201_whenRequestIsValid() throws Exception {
        // GIVEN
        PetResponse fakeResponse = buildPetResponse(PET_NAME);

        String requestBody = buildFakeCreatePetRequest(OWNER_ID, PET_NAME);

        when(petService.create(any(CreatePetRequest.class))).thenReturn(fakeResponse);

        // WHEN & THEN
        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(PET_ID))
                .andExpect(jsonPath("$.ownerId").value(OWNER_ID))
                .andExpect(jsonPath("$.name").value(PET_NAME))
                .andExpect(jsonPath("$.species").value(SPECIES))
                .andExpect(jsonPath("$.breed").value(BREED))
                .andExpect(jsonPath("$.birthDate").value(BIRTH_DATE.toString()))
                .andExpect(jsonPath("$.createdAt").value(CREATED_AT.toString()));

        verify(petService).create(buildCreatePetRequest(OWNER_ID, PET_NAME));
    }

    @Test
    void create_shouldReturn400WithFieldErrors_whenRequestIsInvalid() throws Exception {
        // GIVEN
        String invalidRequestBody = buildFakeCreatePetRequest(OWNER_ID, "");

        // WHEN & THEN
        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRequestBody))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(ApiMessages.VALIDATION_ERROR))
                .andExpect(jsonPath("$.errors.name").value(ApiMessages.PET_NAME_REQUIRED));

        verifyNoInteractions(petService);
    }

    @Test
    void create_shouldReturn404_whenOwnerIsNotFound() throws Exception {
        // GIVEN
        when(petService.create(any(CreatePetRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND,
                        ApiMessages.OWNER_NOT_FOUND));

        String requestBody = buildFakeCreatePetRequest(NON_EXISTENT_OWNER_ID, PET_NAME);

        // WHEN & THEN
        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(ApiMessages.OWNER_NOT_FOUND));

        verify(petService).create(buildCreatePetRequest(NON_EXISTENT_OWNER_ID, PET_NAME));
    }

    @Test
    void create_shouldReturn409_whenPetNameIsInUse() throws Exception {
        // GIVEN
        when(petService.create(any(CreatePetRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT,
                        ApiMessages.PET_NAME_CONFLICT));

        String requestBody = buildFakeCreatePetRequest(OWNER_ID, PET_NAME);

        // WHEN & THEN
        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(ApiMessages.PET_NAME_CONFLICT));

        verify(petService).create(buildCreatePetRequest(OWNER_ID, PET_NAME));
    }

    // #endregion

    // #region UPDATE

    @Test
    void update_shouldReturn200_whenRequestIsValid() throws Exception {
        // GIVEN
        PetResponse fakeResponse = buildPetResponse(UPDATE_PET_NAME);

        String requestBody = buildFakeUpdatePetRequest(UPDATE_PET_NAME);

        when(petService.update(anyLong(), any(UpdatePetRequest.class))).thenReturn(fakeResponse);

        // WHEN & THEN
        mockMvc.perform(put(BASE_URL + "/{id}", PET_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(PET_ID))
                .andExpect(jsonPath("$.ownerId").value(OWNER_ID))
                .andExpect(jsonPath("$.name").value(UPDATE_PET_NAME))
                .andExpect(jsonPath("$.species").value(SPECIES))
                .andExpect(jsonPath("$.breed").value(BREED))
                .andExpect(jsonPath("$.birthDate").value(BIRTH_DATE.toString()))
                .andExpect(jsonPath("$.createdAt").value(CREATED_AT.toString()));

        verify(petService).update(PET_ID, buildUpdatePetRequest(UPDATE_PET_NAME));
    }

    @Test
    void update_shouldReturn400WithFieldErrors_whenRequestIsInvalid() throws Exception {
        // GIVEN
        String requestBody = buildFakeUpdatePetRequest("");

        // WHEN & THEN
        mockMvc.perform(put(BASE_URL + "/{id}", PET_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(ApiMessages.VALIDATION_ERROR))
                .andExpect(jsonPath("$.errors.name").value(ApiMessages.PET_NAME_REQUIRED));

        verifyNoInteractions(petService);
    }

    @Test
    void update_shouldReturn404_whenPetIsNotFound() throws Exception {
        // GIVEN
        when(petService.update(anyLong(), any(UpdatePetRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND,
                        ApiMessages.PET_NOT_FOUND));

        String requestBody = buildFakeUpdatePetRequest(PET_NAME);

        // WHEN & THEN
        mockMvc.perform(put(BASE_URL + "/{id}", NON_EXISTENT_PET_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(ApiMessages.PET_NOT_FOUND));

        verify(petService).update(NON_EXISTENT_PET_ID, buildUpdatePetRequest(PET_NAME));
    }

    @Test
    void update_shouldReturn409_whenPetNameIsInUse() throws Exception {
        // GIVEN
        when(petService.update(anyLong(), any(UpdatePetRequest.class)))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT,
                        ApiMessages.PET_NAME_CONFLICT));

        String requestBody = buildFakeUpdatePetRequest(PET_NAME);

        // WHEN & THEN
        mockMvc.perform(put(BASE_URL + "/{id}", PET_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value(ApiMessages.PET_NAME_CONFLICT));

        verify(petService).update(PET_ID, buildUpdatePetRequest(PET_NAME));
    }

    // #endregion

    // #region FIND

    @Test
    void findById_shouldReturn200() throws Exception {
        // GIVEN
        when(petService.findById(PET_ID)).thenReturn(buildPetResponse(PET_NAME));

        // WHEN & THEN
        mockMvc.perform(get(BASE_URL + "/{id}", PET_ID)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(PET_ID));

        verify(petService).findById(PET_ID);
    }

    @Test
    void findById_shouldReturn404() throws Exception {
        // GIVEN
        when(petService.findById(NON_EXISTENT_PET_ID))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, ApiMessages.PET_NOT_FOUND));

        // WHEN & THEN
        mockMvc.perform(get(BASE_URL + "/{id}", NON_EXISTENT_PET_ID)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(ApiMessages.PET_NOT_FOUND));

        verify(petService).findById(NON_EXISTENT_PET_ID);
    }

    @Test
    void findByOwner_shouldReturn200_withNonEmptyList() throws Exception {
        // GIVEN
        when(petService.findByOwner(OWNER_ID)).thenReturn(List.of(buildPetResponse(PET_NAME)));

        // WHEN & THEN
        mockMvc.perform(get(BASE_URL)
                .param("ownerId", OWNER_ID.toString())
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(PET_ID))
                .andExpect(jsonPath("$[0].ownerId").value(OWNER_ID));

        verify(petService).findByOwner(OWNER_ID);
    }

    @Test
    void findByOwner_shouldReturn200_butEmptyList() throws Exception {
        // GIVEN
        when(petService.findByOwner(OWNER_ID)).thenReturn(List.of());

        // WHEN & THEN
        mockMvc.perform(get(BASE_URL)
                .param("ownerId", OWNER_ID.toString())
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(petService).findByOwner(OWNER_ID);
    }

    @Test
    void findByOwner_shouldReturn400_whenOwnerIdIsMissing() throws Exception {
        // WHEN & THEN
        mockMvc.perform(get(BASE_URL)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(petService);
    }

    @Test
    void findByOwner_shouldReturn404() throws Exception {
        // GIVEN
        when(petService.findByOwner(NON_EXISTENT_OWNER_ID))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, ApiMessages.OWNER_NOT_FOUND));

        // WHEN & THEN
        mockMvc.perform(get(BASE_URL)
                .param("ownerId", NON_EXISTENT_OWNER_ID.toString())
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value(ApiMessages.OWNER_NOT_FOUND));

        verify(petService).findByOwner(NON_EXISTENT_OWNER_ID);
    }

    // #endregion

    // #region BUILDERS

    private CreatePetRequest buildCreatePetRequest(Long ownerId, String petName) {
        return new CreatePetRequest(ownerId, petName, SPECIES, BREED, BIRTH_DATE);
    }

    private UpdatePetRequest buildUpdatePetRequest(String petName) {
        return new UpdatePetRequest(petName, SPECIES, BREED, BIRTH_DATE);
    }

    private PetResponse buildPetResponse(String petName) {
        return new PetResponse(PET_ID, OWNER_ID, petName, SPECIES, BREED, BIRTH_DATE, CREATED_AT);
    }

    private String buildFakeCreatePetRequest(Long ownerId, String petName) {
        return """
                {
                    "ownerId": %d,
                    "name": "%s",
                    "species": "%s",
                    "breed": "%s",
                    "birthDate": "%s"
                }
                """.formatted(ownerId, petName, SPECIES, BREED, BIRTH_DATE);
    }

    private String buildFakeUpdatePetRequest(String petName) {
        return """
                {
                    "name": "%s",
                    "species": "%s",
                    "breed": "%s",
                    "birthDate": "%s"
                }
                """.formatted(petName, SPECIES, BREED, BIRTH_DATE);
    }

    // #endregion

}