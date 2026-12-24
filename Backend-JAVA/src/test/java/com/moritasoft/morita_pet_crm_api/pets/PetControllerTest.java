package com.moritasoft.morita_pet_crm_api.pets;

import static com.moritasoft.morita_pet_crm_api.auth.TestSecurityUtils.authenticatedUser;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.BIRTH_DATE;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.BREED;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.COMPANY_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.CREATED_AT_PROPERTY;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.NON_EXISTENT_OWNER_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.NON_EXISTENT_PET_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.OWNER_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PAGE_NUMBER;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PAGE_SIZE;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PAGE_TOTAL_ELEMENTS;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PAGE_TOTAL_PAGES;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PET_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PET_NAME;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PET_NAME_UPDATED;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PET_CREATED_AT;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.SPECIES;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import com.moritasoft.morita_pet_crm_api.auth.JwtService;
import com.moritasoft.morita_pet_crm_api.auth.SecurityConfig;
import com.moritasoft.morita_pet_crm_api.users.UserRepository;
import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;
import com.moritasoft.morita_pet_crm_api.utils.PagedResponse;

@WebMvcTest(controllers = PetController.class)
@Import(SecurityConfig.class)
class PetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PetService petService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    private static final String BASE_URL = "/api/v1/pets";

    private static final Pageable EXPECTED_PAGEABLE =
            PageRequest.of(PAGE_NUMBER, PAGE_SIZE,
                    Sort.by(Sort.Direction.DESC, CREATED_AT_PROPERTY));

    @Nested
    class SecurityTests {

        @Test
        void findById_shouldReturn401_whenUnauthenticated() throws Exception {
            // WHEN & THEN
            mockMvc.perform(get(BASE_URL + "/{id}", PET_ID)
                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(status().isUnauthorized())
                    .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.AUTHENTICATION_REQUIRED));

            verifyNoInteractions(petService);
        }

    }

    @Nested
    class CreateTests {

        @Test
        void create_shouldReturn201_whenRequestIsValid() throws Exception {
            // GIVEN
            PetResponse fakeResponse = buildPetResponse(PET_NAME);
            String requestBody = buildFakeCreatePetRequest(OWNER_ID, PET_NAME);

            when(petService.create(anyLong(), any(CreatePetRequest.class))).thenReturn(fakeResponse);

            // WHEN & THEN
            mockMvc.perform(post(BASE_URL)
                    .with(authenticatedUser(COMPANY_ID))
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
                    .andExpect(jsonPath("$.createdAt").value(PET_CREATED_AT.toString()));

            verify(petService).create(COMPANY_ID, buildCreatePetRequest(OWNER_ID, PET_NAME));
        }

        @Test
        void create_shouldReturn400WithFieldErrors_whenRequestIsInvalid() throws Exception {
            // GIVEN
            String invalidRequestBody = buildFakeCreatePetRequest(OWNER_ID, "");

            // WHEN & THEN
            mockMvc.perform(post(BASE_URL)
                    .with(authenticatedUser(COMPANY_ID))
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
            when(petService.create(anyLong(), any(CreatePetRequest.class)))
                    .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, ApiMessages.OWNER_NOT_FOUND));

            String requestBody = buildFakeCreatePetRequest(NON_EXISTENT_OWNER_ID, PET_NAME);

            // WHEN & THEN
            mockMvc.perform(post(BASE_URL)
                    .with(authenticatedUser(COMPANY_ID))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.OWNER_NOT_FOUND));

            verify(petService).create(COMPANY_ID, buildCreatePetRequest(NON_EXISTENT_OWNER_ID, PET_NAME));
        }

        @Test
        void create_shouldReturn409_whenPetNameIsInUse() throws Exception {
            // GIVEN
            when(petService.create(anyLong(), any(CreatePetRequest.class)))
                    .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, ApiMessages.PET_NAME_CONFLICT));

            String requestBody = buildFakeCreatePetRequest(OWNER_ID, PET_NAME);

            // WHEN & THEN
            mockMvc.perform(post(BASE_URL)
                    .with(authenticatedUser(COMPANY_ID))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(status().isConflict())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.PET_NAME_CONFLICT));

            verify(petService).create(COMPANY_ID, buildCreatePetRequest(OWNER_ID, PET_NAME));
        }

    }

    @Nested
    class UpdateTests {

        @Test
        void update_shouldReturn200_whenRequestIsValid() throws Exception {
            // GIVEN
            PetResponse fakeResponse = buildPetResponse(PET_NAME_UPDATED);
            String requestBody = buildFakeUpdatePetRequest(PET_NAME_UPDATED);

            when(petService.update(anyLong(), anyLong(), any(UpdatePetRequest.class))).thenReturn(fakeResponse);

            // WHEN & THEN
            mockMvc.perform(put(BASE_URL + "/{id}", PET_ID)
                    .with(authenticatedUser(COMPANY_ID))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(PET_ID))
                    .andExpect(jsonPath("$.ownerId").value(OWNER_ID))
                    .andExpect(jsonPath("$.name").value(PET_NAME_UPDATED))
                    .andExpect(jsonPath("$.species").value(SPECIES))
                    .andExpect(jsonPath("$.breed").value(BREED))
                    .andExpect(jsonPath("$.birthDate").value(BIRTH_DATE.toString()))
                    .andExpect(jsonPath("$.createdAt").value(PET_CREATED_AT.toString()));

            verify(petService).update(COMPANY_ID, PET_ID, buildUpdatePetRequest(PET_NAME_UPDATED));
        }

        @Test
        void update_shouldReturn400WithFieldErrors_whenRequestIsInvalid() throws Exception {
            // GIVEN
            String requestBody = buildFakeUpdatePetRequest("");

            // WHEN & THEN
            mockMvc.perform(put(BASE_URL + "/{id}", PET_ID)
                    .with(authenticatedUser(COMPANY_ID))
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
            when(petService.update(anyLong(), anyLong(), any(UpdatePetRequest.class)))
                    .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, ApiMessages.PET_NOT_FOUND));

            String requestBody = buildFakeUpdatePetRequest(PET_NAME);

            // WHEN & THEN
            mockMvc.perform(put(BASE_URL + "/{id}", NON_EXISTENT_PET_ID)
                    .with(authenticatedUser(COMPANY_ID))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(status().isNotFound())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.PET_NOT_FOUND));

            verify(petService).update(COMPANY_ID, NON_EXISTENT_PET_ID, buildUpdatePetRequest(PET_NAME));
        }

        @Test
        void update_shouldReturn409_whenPetNameIsInUse() throws Exception {
            // GIVEN
            when(petService.update(anyLong(), anyLong(), any(UpdatePetRequest.class)))
                    .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT, ApiMessages.PET_NAME_CONFLICT));

            String requestBody = buildFakeUpdatePetRequest(PET_NAME);

            // WHEN & THEN
            mockMvc.perform(put(BASE_URL + "/{id}", PET_ID)
                    .with(authenticatedUser(COMPANY_ID))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(requestBody))
                    .andExpect(status().isConflict())
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(jsonPath("$.detail").value(ApiMessages.PET_NAME_CONFLICT));

            verify(petService).update(COMPANY_ID, PET_ID, buildUpdatePetRequest(PET_NAME));
        }

    }

    @Nested
    class FindTests {

        @Test
        void findById_shouldReturn200() throws Exception {
            // GIVEN
            when(petService.findById(COMPANY_ID, PET_ID)).thenReturn(buildPetResponse(PET_NAME));

            // WHEN & THEN
            mockMvc.perform(get(BASE_URL + "/{id}", PET_ID)
                    .with(authenticatedUser(COMPANY_ID))
                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(PET_ID));

            verify(petService).findById(COMPANY_ID, PET_ID);
        }

        @Test
        void findById_shouldReturn404() throws Exception {
            // GIVEN
            when(petService.findById(COMPANY_ID, NON_EXISTENT_PET_ID))
                    .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, ApiMessages.PET_NOT_FOUND));

            // WHEN & THEN
            mockMvc.perform(get(BASE_URL + "/{id}", NON_EXISTENT_PET_ID)
                    .with(authenticatedUser(COMPANY_ID))
                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail").value(ApiMessages.PET_NOT_FOUND));

            verify(petService).findById(COMPANY_ID, NON_EXISTENT_PET_ID);
        }

        @Test
        void findByOwner_shouldReturn200_withNonEmptyList() throws Exception {
            // GIVEN
            when(petService.findByOwner(COMPANY_ID, OWNER_ID, EXPECTED_PAGEABLE))
                    .thenReturn(PagedResponse.from(
                            new PageImpl<>(List.of(buildPetResponse(PET_NAME)),
                                    EXPECTED_PAGEABLE, PAGE_TOTAL_ELEMENTS)));

            // WHEN & THEN
            mockMvc.perform(get(BASE_URL)
                    .with(authenticatedUser(COMPANY_ID))
                    .param("ownerId", OWNER_ID.toString())
                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content.length()").value(PAGE_TOTAL_ELEMENTS))
                    .andExpect(jsonPath("$.content[0].id").value(PET_ID))
                    .andExpect(jsonPath("$.content[0].ownerId").value(OWNER_ID))
                    .andExpect(jsonPath("$.page").value(PAGE_NUMBER))
                    .andExpect(jsonPath("$.size").value(PAGE_SIZE))
                    .andExpect(jsonPath("$.totalElements").value(PAGE_TOTAL_ELEMENTS))
                    .andExpect(jsonPath("$.totalPages").value(PAGE_TOTAL_PAGES))
                    .andExpect(jsonPath("$.first").value(true))
                    .andExpect(jsonPath("$.last").value(true));

            verify(petService).findByOwner(COMPANY_ID, OWNER_ID, EXPECTED_PAGEABLE);
        }

        @Test
        void findByOwner_shouldReturn200_butEmptyList() throws Exception {
            // GIVEN
            when(petService.findByOwner(COMPANY_ID, OWNER_ID, EXPECTED_PAGEABLE))
                    .thenReturn(PagedResponse.from(Page.empty(EXPECTED_PAGEABLE)));

            // WHEN & THEN
            mockMvc.perform(get(BASE_URL)
                    .with(authenticatedUser(COMPANY_ID))
                    .param("ownerId", OWNER_ID.toString())
                    .accept(MediaType.APPLICATION_JSON))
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

            verify(petService).findByOwner(COMPANY_ID, OWNER_ID, EXPECTED_PAGEABLE);
        }

        @Test
        void findByOwner_shouldReturn404() throws Exception {
            // GIVEN
            when(petService.findByOwner(COMPANY_ID, NON_EXISTENT_OWNER_ID, EXPECTED_PAGEABLE))
                    .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, ApiMessages.OWNER_NOT_FOUND));

            // WHEN & THEN
            mockMvc.perform(get(BASE_URL)
                    .with(authenticatedUser(COMPANY_ID))
                    .param("ownerId", NON_EXISTENT_OWNER_ID.toString())
                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.detail").value(ApiMessages.OWNER_NOT_FOUND));

            verify(petService).findByOwner(
                    COMPANY_ID, NON_EXISTENT_OWNER_ID, EXPECTED_PAGEABLE);
        }

        @Test
        void findAll_shouldReturn200_withNonEmptyList() throws Exception {
            // GIVEN
            when(petService.findAll(COMPANY_ID, EXPECTED_PAGEABLE))
                    .thenReturn(PagedResponse.from(
                            new PageImpl<>(List.of(buildPetResponse(PET_NAME)),
                                    EXPECTED_PAGEABLE, PAGE_TOTAL_ELEMENTS)));

            // WHEN & THEN
            mockMvc.perform(get(BASE_URL)
                    .with(authenticatedUser(COMPANY_ID))
                    .accept(MediaType.APPLICATION_JSON))
                    .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content").isArray())
                    .andExpect(jsonPath("$.content.length()").value(PAGE_TOTAL_ELEMENTS))
                    .andExpect(jsonPath("$.content[0].id").value(PET_ID))
                    .andExpect(jsonPath("$.content[0].ownerId").value(OWNER_ID))
                    .andExpect(jsonPath("$.page").value(PAGE_NUMBER))
                    .andExpect(jsonPath("$.size").value(PAGE_SIZE))
                    .andExpect(jsonPath("$.totalElements").value(PAGE_TOTAL_ELEMENTS))
                    .andExpect(jsonPath("$.totalPages").value(PAGE_TOTAL_PAGES))
                    .andExpect(jsonPath("$.first").value(true))
                    .andExpect(jsonPath("$.last").value(true));

            verify(petService).findAll(COMPANY_ID, EXPECTED_PAGEABLE);
        }

        @Test
        void findAll_shouldReturn200_withEmptyList() throws Exception {
            // GIVEN
            when(petService.findAll(COMPANY_ID, EXPECTED_PAGEABLE))
                    .thenReturn(PagedResponse.from(Page.empty(EXPECTED_PAGEABLE)));

            // WHEN & THEN
            mockMvc.perform(get(BASE_URL)
                    .with(authenticatedUser(COMPANY_ID))
                    .accept(MediaType.APPLICATION_JSON))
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

            verify(petService).findAll(COMPANY_ID, EXPECTED_PAGEABLE);
        }

    }

    private CreatePetRequest buildCreatePetRequest(Long ownerId, String petName) {
        return new CreatePetRequest(ownerId, petName, SPECIES, BREED, BIRTH_DATE);
    }

    private UpdatePetRequest buildUpdatePetRequest(String petName) {
        return new UpdatePetRequest(petName, SPECIES, BREED, BIRTH_DATE);
    }

    private PetResponse buildPetResponse(String petName) {
        return new PetResponse(PET_ID, OWNER_ID, petName, SPECIES, BREED, BIRTH_DATE,
                PET_CREATED_AT);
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

}
