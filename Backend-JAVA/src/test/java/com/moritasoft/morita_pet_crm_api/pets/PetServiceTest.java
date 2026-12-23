package com.moritasoft.morita_pet_crm_api.pets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import com.moritasoft.morita_pet_crm_api.companies.Company;
import com.moritasoft.morita_pet_crm_api.owners.Owner;
import com.moritasoft.morita_pet_crm_api.owners.OwnerService;
import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;

@ExtendWith(MockitoExtension.class)
class PetServiceTest {

    @Mock
    private OwnerService ownerService;

    @Mock
    private PetRepository petRepository;

    @InjectMocks
    private PetService petService;

    private static final Long COMPANY_ID = 100L;
    private static final Long PET_ID = 10L;
    private static final Long NON_EXISTENT_PET_ID = 999L;
    private static final Long OWNER_ID = 1L;
    private static final Long NON_EXISTENT_OWNER_ID = 999L;
    private static final String OWNER_FULL_NAME = "Amalip";
    private static final String PHONE_NUMBER = "+1234567890";
    private static final String EMAIL = "amalip@example.com";
    private static final String NOTES = "Some notes";
    private static final Instant LAST_VISITED = Instant.parse("2026-02-15T15:30:00Z");
    private static final String PET_NAME = "Morita";
    private static final String UPDATE_PET_NAME = "Maya";
    private static final String SPECIES = "Dog";
    private static final String BREED = "Yorkie";
    private static final LocalDate BIRTH_DATE = LocalDate.parse("2026-05-22");

    // #region CREATE

    @Test
    void create_shouldSavePet() {
        // GIVEN
        CreatePetRequest request = buildCreatePetRequest();

        when(ownerService.getById(COMPANY_ID, OWNER_ID)).thenReturn(buildOwner());
        when(petRepository.existsByOwnerIdAndName(OWNER_ID, PET_NAME)).thenReturn(false);
        when(petRepository.save(any(Pet.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // WHEN
        PetResponse response = petService.create(COMPANY_ID, request);

        // THEN
        assertThat(response.name()).isEqualTo(request.name());
        assertThat(response.ownerId()).isEqualTo(OWNER_ID);

        verify(ownerService).getById(COMPANY_ID, OWNER_ID);
        verify(petRepository).existsByOwnerIdAndName(OWNER_ID, PET_NAME);
        verify(petRepository).save(any(Pet.class));
    }

    @Test
    void create_shouldThrow_whenOwnerIsNotFound() {
        // GIVEN
        CreatePetRequest request = buildCreatePetRequest();

        when(ownerService.getById(COMPANY_ID, OWNER_ID))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, ApiMessages.OWNER_NOT_FOUND));

        // WHEN & THEN
        assertThatThrownBy(() -> petService.create(COMPANY_ID, request))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(rse.getReason()).isEqualTo(ApiMessages.OWNER_NOT_FOUND);
                });

        verify(ownerService).getById(COMPANY_ID, OWNER_ID);
        verifyNoInteractions(petRepository);
    }

    @Test
    void create_shouldThrow_whenPetNameIsInUse() {
        // GIVEN
        CreatePetRequest request = buildCreatePetRequest();

        when(ownerService.getById(COMPANY_ID, OWNER_ID)).thenReturn(buildOwner());
        when(petRepository.existsByOwnerIdAndName(OWNER_ID, PET_NAME)).thenReturn(true);

        // WHEN & THEN
        assertThatThrownBy(() -> petService.create(COMPANY_ID, request))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(rse.getReason()).isEqualTo(ApiMessages.PET_NAME_CONFLICT);
                });

        verify(ownerService).getById(COMPANY_ID, OWNER_ID);
        verify(petRepository).existsByOwnerIdAndName(OWNER_ID, PET_NAME);
        verify(petRepository, never()).save(any());
    }

    // #endregion

    // #region UPDATE

    @Test
    void update_shouldUpdatePetsName() {
        // GIVEN
        UpdatePetRequest request = buildUpdatePetRequest();

        when(petRepository.findByOwnerCompanyIdAndId(COMPANY_ID, PET_ID)).thenReturn(Optional.of(buildPet()));
        when(petRepository.existsByOwnerIdAndNameAndIdNot(OWNER_ID, UPDATE_PET_NAME, PET_ID)).thenReturn(false);

        // WHEN
        PetResponse response = petService.update(COMPANY_ID, PET_ID, request);

        // THEN
        assertThat(response.name()).isEqualTo(request.name());

        verify(petRepository).findByOwnerCompanyIdAndId(COMPANY_ID, PET_ID);
        verify(petRepository).existsByOwnerIdAndNameAndIdNot(OWNER_ID, UPDATE_PET_NAME, PET_ID);
    }

    @Test
    void update_shouldThrow_whenPetIsNotFound() {
        // GIVEN
        UpdatePetRequest request = buildUpdatePetRequest();

        when(petRepository.findByOwnerCompanyIdAndId(COMPANY_ID, NON_EXISTENT_PET_ID))
                .thenReturn(Optional.empty());

        // WHEN & THEN
        assertThatThrownBy(() -> petService.update(COMPANY_ID, NON_EXISTENT_PET_ID, request))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(rse.getReason()).isEqualTo(ApiMessages.PET_NOT_FOUND);
                });

        verify(petRepository).findByOwnerCompanyIdAndId(COMPANY_ID, NON_EXISTENT_PET_ID);
        verify(petRepository, never()).existsByOwnerIdAndNameAndIdNot(any(), any(), any());
    }

    @Test
    void update_shouldThrow_whenPetNameIsInUse() {
        // GIVEN
        UpdatePetRequest request = buildUpdatePetRequest();
        Pet existingPet = buildPet();

        when(petRepository.findByOwnerCompanyIdAndId(COMPANY_ID, PET_ID)).thenReturn(Optional.of(existingPet));
        when(petRepository.existsByOwnerIdAndNameAndIdNot(OWNER_ID, UPDATE_PET_NAME, PET_ID)).thenReturn(true);

        // WHEN & THEN
        assertThatThrownBy(() -> petService.update(COMPANY_ID, PET_ID, request))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(rse.getReason()).isEqualTo(ApiMessages.PET_NAME_CONFLICT);
                });

        assertThat(existingPet.getName()).isEqualTo(PET_NAME);
        verify(petRepository).findByOwnerCompanyIdAndId(COMPANY_ID, PET_ID);
        verify(petRepository).existsByOwnerIdAndNameAndIdNot(OWNER_ID, UPDATE_PET_NAME, PET_ID);
    }

    // #endregion

    // #region FIND

    @Test
    void findById_shouldReturnFoundPet() {
        // GIVEN
        when(petRepository.findByOwnerCompanyIdAndId(COMPANY_ID, PET_ID)).thenReturn(Optional.of(buildPet()));

        // WHEN
        PetResponse response = petService.findById(COMPANY_ID, PET_ID);

        // THEN
        assertThat(response.id()).isEqualTo(PET_ID);

        verify(petRepository).findByOwnerCompanyIdAndId(COMPANY_ID, PET_ID);
    }

    @Test
    void findById_shouldThrow() {
        // GIVEN
        when(petRepository.findByOwnerCompanyIdAndId(COMPANY_ID, NON_EXISTENT_PET_ID))
                .thenReturn(Optional.empty());

        // WHEN & THEN
        assertThatThrownBy(() -> petService.findById(COMPANY_ID, NON_EXISTENT_PET_ID))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(rse.getReason()).isEqualTo(ApiMessages.PET_NOT_FOUND);
                });

        verify(petRepository).findByOwnerCompanyIdAndId(COMPANY_ID, NON_EXISTENT_PET_ID);
    }

    @Test
    void findByOwner_shouldReturnListOfPets() {
        // GIVEN
        when(petRepository.findByOwnerCompanyIdAndOwnerId(COMPANY_ID, OWNER_ID))
                .thenReturn(List.of(buildPet()));

        // WHEN
        List<PetResponse> response = petService.findByOwner(COMPANY_ID, OWNER_ID);

        // THEN
        assertThat(response).hasSize(1);
        assertThat(response.getFirst().id()).isEqualTo(PET_ID);

        verify(ownerService).assertExists(COMPANY_ID, OWNER_ID);
        verify(petRepository).findByOwnerCompanyIdAndOwnerId(COMPANY_ID, OWNER_ID);
    }

    @Test
    void findByOwner_shouldReturnEmptyList() {
        // GIVEN
        when(petRepository.findByOwnerCompanyIdAndOwnerId(COMPANY_ID, OWNER_ID))
                .thenReturn(List.of());

        // WHEN
        List<PetResponse> response = petService.findByOwner(COMPANY_ID, OWNER_ID);

        // THEN
        assertThat(response).isEmpty();

        verify(ownerService).assertExists(COMPANY_ID, OWNER_ID);
        verify(petRepository).findByOwnerCompanyIdAndOwnerId(COMPANY_ID, OWNER_ID);
    }

    @Test
    void findByOwner_shouldThrow_whenOwnerIsNotFound() {
        // GIVEN
        doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, ApiMessages.OWNER_NOT_FOUND))
                .when(ownerService).assertExists(COMPANY_ID, NON_EXISTENT_OWNER_ID);

        // WHEN & THEN
        assertThatThrownBy(() -> petService.findByOwner(COMPANY_ID, NON_EXISTENT_OWNER_ID))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(rse.getReason()).isEqualTo(ApiMessages.OWNER_NOT_FOUND);
                });

        verify(ownerService).assertExists(COMPANY_ID, NON_EXISTENT_OWNER_ID);
        verify(petRepository, never()).findByOwnerCompanyIdAndOwnerId(any(), any());
    }

    // #endregion

    // #region BUILDERS

    private Company buildCompany() {
        Company company = new Company("Morita Pet", "morita-pet", null, "#1E293B", "#38BDF8", true);
        ReflectionTestUtils.setField(company, "id", COMPANY_ID);
        return company;
    }

    private Owner buildOwner() {
        Owner owner = new Owner(buildCompany(), OWNER_FULL_NAME, PHONE_NUMBER, EMAIL, NOTES, LAST_VISITED);
        ReflectionTestUtils.setField(owner, "id", OWNER_ID);
        return owner;
    }

    private Pet buildPet() {
        Pet pet = new Pet(PET_NAME, SPECIES, BREED, BIRTH_DATE, buildOwner());
        ReflectionTestUtils.setField(pet, "id", PET_ID);
        return pet;
    }

    private CreatePetRequest buildCreatePetRequest() {
        return new CreatePetRequest(OWNER_ID, PET_NAME, SPECIES, BREED, BIRTH_DATE);
    }

    private UpdatePetRequest buildUpdatePetRequest() {
        return new UpdatePetRequest(UPDATE_PET_NAME, SPECIES, BREED, BIRTH_DATE);
    }

    // #endregion
}
