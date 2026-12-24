package com.moritasoft.morita_pet_crm_api.pets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.moritasoft.morita_pet_crm_api.TestFixtures;
import com.moritasoft.morita_pet_crm_api.owners.OwnerService;
import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;
import com.moritasoft.morita_pet_crm_api.utils.PagedResponse;

import static com.moritasoft.morita_pet_crm_api.TestFixtures.BIRTH_DATE;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.BREED;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.COMPANY_ID;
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
import static com.moritasoft.morita_pet_crm_api.TestFixtures.SPECIES;

@ExtendWith(MockitoExtension.class)
class PetServiceTest {

    @Mock
    private OwnerService ownerService;

    @Mock
    private PetRepository petRepository;

    @InjectMocks
    private PetService petService;

    @Nested
    class CreateTests {

        @Test
        void create_shouldSavePet() {
            // GIVEN
            CreatePetRequest request = buildCreatePetRequest();

            when(ownerService.getById(COMPANY_ID, OWNER_ID)).thenReturn(TestFixtures.owner());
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

            when(ownerService.getById(COMPANY_ID, OWNER_ID)).thenReturn(TestFixtures.owner());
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
    }

    @Nested
    class UpdateTests {

        @Test
        void update_shouldUpdatePetsName() {
            // GIVEN
            UpdatePetRequest request = buildUpdatePetRequest();

            when(petRepository.findByOwnerCompanyIdAndId(COMPANY_ID, PET_ID))
                    .thenReturn(Optional.of(TestFixtures.pet()));
            when(petRepository.existsByOwnerIdAndNameAndIdNot(
                    OWNER_ID, PET_NAME_UPDATED, PET_ID)).thenReturn(false);

            // WHEN
            PetResponse response = petService.update(COMPANY_ID, PET_ID, request);

            // THEN
            assertThat(response.name()).isEqualTo(request.name());

            verify(petRepository).findByOwnerCompanyIdAndId(COMPANY_ID, PET_ID);
            verify(petRepository).existsByOwnerIdAndNameAndIdNot(
                    OWNER_ID, PET_NAME_UPDATED, PET_ID);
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
            Pet existingPet = TestFixtures.pet();

            when(petRepository.findByOwnerCompanyIdAndId(COMPANY_ID, PET_ID)).thenReturn(Optional.of(existingPet));
            when(petRepository.existsByOwnerIdAndNameAndIdNot(
                    OWNER_ID, PET_NAME_UPDATED, PET_ID)).thenReturn(true);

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
            verify(petRepository).existsByOwnerIdAndNameAndIdNot(
                    OWNER_ID, PET_NAME_UPDATED, PET_ID);
        }
    }

    @Nested
    class FindTests {

        @Test
        void findById_shouldReturnFoundPet() {
            // GIVEN
            when(petRepository.findByOwnerCompanyIdAndId(COMPANY_ID, PET_ID))
                    .thenReturn(Optional.of(TestFixtures.pet()));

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
            Pageable pageable = PageRequest.of(PAGE_NUMBER, PAGE_SIZE);
            Page<Pet> page = new PageImpl<>(
                    List.of(TestFixtures.pet()), pageable, PAGE_TOTAL_ELEMENTS);
            when(petRepository.findByOwnerCompanyIdAndOwnerId(COMPANY_ID, OWNER_ID, pageable))
                    .thenReturn(page);

            // WHEN
            PagedResponse<PetResponse> response =
                    petService.findByOwner(COMPANY_ID, OWNER_ID, pageable);

            // THEN
            assertThat(response.content()).hasSize(PAGE_TOTAL_ELEMENTS);
            assertThat(response.content().getFirst().id()).isEqualTo(PET_ID);
            assertThat(response.page()).isEqualTo(PAGE_NUMBER);
            assertThat(response.size()).isEqualTo(PAGE_SIZE);
            assertThat(response.totalElements()).isEqualTo(PAGE_TOTAL_ELEMENTS);
            assertThat(response.totalPages()).isEqualTo(PAGE_TOTAL_PAGES);
            assertThat(response.first()).isTrue();
            assertThat(response.last()).isTrue();

            verify(ownerService).assertExists(COMPANY_ID, OWNER_ID);
            verify(petRepository).findByOwnerCompanyIdAndOwnerId(COMPANY_ID, OWNER_ID, pageable);
        }

        @Test
        void findByOwner_shouldReturnEmptyList() {
            // GIVEN
            Pageable pageable = PageRequest.of(PAGE_NUMBER, PAGE_SIZE);
            when(petRepository.findByOwnerCompanyIdAndOwnerId(COMPANY_ID, OWNER_ID, pageable))
                    .thenReturn(Page.empty(pageable));

            // WHEN
            PagedResponse<PetResponse> response =
                    petService.findByOwner(COMPANY_ID, OWNER_ID, pageable);

            // THEN
            assertThat(response.content()).isEmpty();
            assertThat(response.page()).isEqualTo(PAGE_NUMBER);
            assertThat(response.size()).isEqualTo(PAGE_SIZE);
            assertThat(response.totalElements()).isZero();
            assertThat(response.totalPages()).isZero();
            assertThat(response.first()).isTrue();
            assertThat(response.last()).isTrue();

            verify(ownerService).assertExists(COMPANY_ID, OWNER_ID);
            verify(petRepository).findByOwnerCompanyIdAndOwnerId(COMPANY_ID, OWNER_ID, pageable);
        }

        @Test
        void findByOwner_shouldThrow_whenOwnerIsNotFound() {
            // GIVEN
            Pageable pageable = PageRequest.of(PAGE_NUMBER, PAGE_SIZE);
            doThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, ApiMessages.OWNER_NOT_FOUND))
                    .when(ownerService).assertExists(COMPANY_ID, NON_EXISTENT_OWNER_ID);

            // WHEN & THEN
            assertThatThrownBy(() ->
                    petService.findByOwner(COMPANY_ID, NON_EXISTENT_OWNER_ID, pageable))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.OWNER_NOT_FOUND);
                    });

            verify(ownerService).assertExists(COMPANY_ID, NON_EXISTENT_OWNER_ID);
            verify(petRepository, never()).findByOwnerCompanyIdAndOwnerId(any(), any(), any());
        }

        @Test
        void findByOwner_shouldRejectInvalidSort() {
            // GIVEN
            Pageable pageable = PageRequest.of(
                    PAGE_NUMBER,
                    PAGE_SIZE,
                    Sort.by("password"));

            // WHEN & THEN
            assertThatThrownBy(() -> petService.findByOwner(COMPANY_ID, OWNER_ID, pageable))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.INVALID_SORT_PARAMETER);
                    });

            verifyNoInteractions(ownerService, petRepository);
        }

        @Test
        void findAll_shouldReturnPetsList() {
            // GIVEN
            Pageable pageable = PageRequest.of(PAGE_NUMBER, PAGE_SIZE);
            Page<Pet> page = new PageImpl<>(
                    List.of(TestFixtures.pet()), pageable, PAGE_TOTAL_ELEMENTS);
            when(petRepository.findAllByOwnerCompanyId(COMPANY_ID, pageable)).thenReturn(page);

            // WHEN
            PagedResponse<PetResponse> response = petService.findAll(COMPANY_ID, pageable);

            // THEN
            assertThat(response.content()).hasSize(PAGE_TOTAL_ELEMENTS);
            assertThat(response.content().getFirst().id()).isEqualTo(PET_ID);
            assertThat(response.page()).isEqualTo(PAGE_NUMBER);
            assertThat(response.size()).isEqualTo(PAGE_SIZE);
            assertThat(response.totalElements()).isEqualTo(PAGE_TOTAL_ELEMENTS);
            assertThat(response.totalPages()).isEqualTo(PAGE_TOTAL_PAGES);
            assertThat(response.first()).isTrue();
            assertThat(response.last()).isTrue();

            verify(petRepository).findAllByOwnerCompanyId(COMPANY_ID, pageable);
        }

        @Test
        void findAll_shouldReturnEmptyPetsList() {
            // GIVEN
            Pageable pageable = PageRequest.of(PAGE_NUMBER, PAGE_SIZE);
            when(petRepository.findAllByOwnerCompanyId(COMPANY_ID, pageable))
                    .thenReturn(Page.empty(pageable));

            // WHEN
            PagedResponse<PetResponse> response = petService.findAll(COMPANY_ID, pageable);

            // THEN
            assertThat(response.content()).isEmpty();
            assertThat(response.page()).isEqualTo(PAGE_NUMBER);
            assertThat(response.size()).isEqualTo(PAGE_SIZE);
            assertThat(response.totalElements()).isZero();
            assertThat(response.totalPages()).isZero();
            assertThat(response.first()).isTrue();
            assertThat(response.last()).isTrue();

            verify(petRepository).findAllByOwnerCompanyId(COMPANY_ID, pageable);
        }

        @Test
        void findAll_shouldRejectInvalidSort() {
            // GIVEN
            Pageable pageable = PageRequest.of(
                    PAGE_NUMBER,
                    PAGE_SIZE,
                    Sort.by("password"));

            // WHEN & THEN
            assertThatThrownBy(() -> petService.findAll(COMPANY_ID, pageable))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.INVALID_SORT_PARAMETER);
                    });

            verifyNoInteractions(petRepository);
        }
    }

    private CreatePetRequest buildCreatePetRequest() {
        return new CreatePetRequest(OWNER_ID, PET_NAME, SPECIES, BREED, BIRTH_DATE);
    }

    private UpdatePetRequest buildUpdatePetRequest() {
        return new UpdatePetRequest(PET_NAME_UPDATED, SPECIES, BREED, BIRTH_DATE);
    }

}
