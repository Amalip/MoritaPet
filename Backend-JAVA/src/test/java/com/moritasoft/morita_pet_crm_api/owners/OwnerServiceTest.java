package com.moritasoft.morita_pet_crm_api.owners;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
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

import com.moritasoft.morita_pet_crm_api.companies.CompanyService;
import com.moritasoft.morita_pet_crm_api.TestFixtures;
import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;
import com.moritasoft.morita_pet_crm_api.utils.PagedResponse;

import static com.moritasoft.morita_pet_crm_api.TestFixtures.COMPANY_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.EMAIL;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.LAST_VISITED;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.NOTES;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.NON_EXISTENT_OWNER_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.OWNER_FULL_NAME;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.OWNER_FULL_NAME_UPDATED;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.OWNER_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PAGE_NUMBER;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PAGE_SIZE;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PAGE_TOTAL_ELEMENTS;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PAGE_TOTAL_PAGES;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.PHONE_NUMBER;

@ExtendWith(MockitoExtension.class)
class OwnerServiceTest {

    @Mock
    private OwnerRepository ownerRepository;

    @Mock
    private CompanyService companyService;

    @InjectMocks
    private OwnerService ownerService;

    private static final String UNSANITIZED_PHONE_NUMBER = "+ 123-456-7890 ";

    @Nested
    class CreateTests {

        @Test
        void createFromClinicVisit_shouldSaveOwnerWithLastVisited_whenPhoneIsUnique() {
            // GIVEN
            CreateOwnerRequest request = buildCreateOwnerRequest();

            when(ownerRepository.existsByCompanyIdAndPhoneNumber(COMPANY_ID, PHONE_NUMBER)).thenReturn(false);
            when(companyService.getReferenceById(COMPANY_ID)).thenReturn(TestFixtures.activeCompany());
            when(ownerRepository.save(any(Owner.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // WHEN
            OwnerResponse response = ownerService.createFromClinicVisit(COMPANY_ID, request);

            // THEN
            assertThat(response.fullName()).isEqualTo(request.fullName());
            assertThat(response.lastVisited()).isNotNull();

            verify(ownerRepository).existsByCompanyIdAndPhoneNumber(COMPANY_ID, PHONE_NUMBER);
            verify(companyService).getReferenceById(COMPANY_ID);
            verify(ownerRepository).save(any(Owner.class));
        }

        @Test
        void createFromClinicVisit_shouldThrow_whenPhoneIsInUse() {
            // GIVEN
            CreateOwnerRequest request = buildCreateOwnerRequest();

            when(ownerRepository.existsByCompanyIdAndPhoneNumber(COMPANY_ID, PHONE_NUMBER)).thenReturn(true);

            // WHEN & THEN
            assertThatThrownBy(() -> ownerService.createFromClinicVisit(COMPANY_ID, request))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.OWNER_PHONE_CONFLICT);
                    });

            verify(ownerRepository).existsByCompanyIdAndPhoneNumber(COMPANY_ID, PHONE_NUMBER);
            verifyNoInteractions(companyService);
            verify(ownerRepository, never()).save(any());
        }
    }

    @Nested
    class FindTests {

        @Test
        void findAll_shouldReturnOwnersList() {
            // GIVEN
            List<Owner> list = List.of(TestFixtures.owner());
            Pageable pageable = PageRequest.of(PAGE_NUMBER, PAGE_SIZE);
            Page<Owner> page = new PageImpl<>(list, pageable, PAGE_TOTAL_ELEMENTS);

            when(ownerRepository.findAllByCompanyId(COMPANY_ID, pageable)).thenReturn(page);

            // WHEN
            PagedResponse<OwnerResponse> response = ownerService.findAll(COMPANY_ID, pageable);

            // THEN
            assertThat(response.content()).hasSize(PAGE_TOTAL_ELEMENTS);
            assertThat(response.content().getFirst().id()).isEqualTo(list.getFirst().getId());
            assertThat(response.page()).isEqualTo(PAGE_NUMBER);
            assertThat(response.size()).isEqualTo(PAGE_SIZE);
            assertThat(response.totalElements()).isEqualTo(PAGE_TOTAL_ELEMENTS);
            assertThat(response.totalPages()).isEqualTo(PAGE_TOTAL_PAGES);
            assertThat(response.first()).isTrue();
            assertThat(response.last()).isTrue();

            verify(ownerRepository).findAllByCompanyId(COMPANY_ID, pageable);
        }

        @Test
        void findAll_shouldReturnEmptyOwnersList() {
            // GIVEN
            Pageable pageable = PageRequest.of(PAGE_NUMBER, PAGE_SIZE);
            when(ownerRepository.findAllByCompanyId(COMPANY_ID, pageable))
                    .thenReturn(Page.empty(pageable));

            // WHEN
            PagedResponse<OwnerResponse> response = ownerService.findAll(COMPANY_ID, pageable);

            // THEN
            assertThat(response.content()).isEmpty();
            assertThat(response.page()).isEqualTo(PAGE_NUMBER);
            assertThat(response.size()).isEqualTo(PAGE_SIZE);
            assertThat(response.totalElements()).isZero();
            assertThat(response.totalPages()).isZero();
            assertThat(response.first()).isTrue();
            assertThat(response.last()).isTrue();

            verify(ownerRepository).findAllByCompanyId(COMPANY_ID, pageable);
        }

        @Test
        void findAll_shouldRejectInvalidSort() {
            // GIVEN
            Pageable pageable = PageRequest.of(
                    PAGE_NUMBER,
                    PAGE_SIZE,
                    Sort.by("password"));

            // WHEN & THEN
            assertThatThrownBy(() -> ownerService.findAll(COMPANY_ID, pageable))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.INVALID_SORT_PARAMETER);
                    });

            verifyNoInteractions(ownerRepository);
        }

        @Test
        void findByPhoneNumber_shouldReturnOwner() {
            // GIVEN
            Owner foundOwner = TestFixtures.owner();
            when(ownerRepository.findByCompanyIdAndPhoneNumber(COMPANY_ID, PHONE_NUMBER))
                    .thenReturn(Optional.of(foundOwner));

            // WHEN
            OwnerResponse response = ownerService.findByPhoneNumber(COMPANY_ID, PHONE_NUMBER);

            // THEN
            assertThat(response.id()).isEqualTo(foundOwner.getId());

            verify(ownerRepository).findByCompanyIdAndPhoneNumber(COMPANY_ID, PHONE_NUMBER);
        }

        @Test
        void findByPhoneNumber_shouldReturnOwner_whenPhoneIsNotSanitized() {
            // GIVEN
            Owner foundOwner = TestFixtures.owner();
            when(ownerRepository.findByCompanyIdAndPhoneNumber(COMPANY_ID, PHONE_NUMBER))
                    .thenReturn(Optional.of(foundOwner));

            // WHEN
            OwnerResponse response = ownerService.findByPhoneNumber(COMPANY_ID, UNSANITIZED_PHONE_NUMBER);

            // THEN
            assertThat(response.id()).isEqualTo(foundOwner.getId());

            verify(ownerRepository).findByCompanyIdAndPhoneNumber(COMPANY_ID, PHONE_NUMBER);
        }

        @Test
        void findByPhoneNumber_shouldThrow() {
            // GIVEN
            when(ownerRepository.findByCompanyIdAndPhoneNumber(COMPANY_ID, PHONE_NUMBER))
                    .thenReturn(Optional.empty());

            // WHEN & THEN
            assertThatThrownBy(() -> ownerService.findByPhoneNumber(COMPANY_ID, PHONE_NUMBER))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.OWNER_NOT_FOUND_BY_PHONE);
                    });

            verify(ownerRepository).findByCompanyIdAndPhoneNumber(COMPANY_ID, PHONE_NUMBER);
        }
    }

    @Nested
    class UpdateTests {

        @Test
        void update_shouldReturnUpdatedOwner() {
            // GIVEN
            UpdateOwnerRequest request = buildUpdateOwnerRequest();

            when(ownerRepository.findByCompanyIdAndId(COMPANY_ID, OWNER_ID))
                    .thenReturn(Optional.of(TestFixtures.owner()));
            when(ownerRepository.existsByCompanyIdAndPhoneNumberAndIdNot(COMPANY_ID, PHONE_NUMBER, OWNER_ID))
                    .thenReturn(false);

            // WHEN
            OwnerResponse response = ownerService.update(COMPANY_ID, OWNER_ID, request);

            // THEN
            assertThat(response.fullName()).isEqualTo(request.fullName());
            assertThat(response.lastVisited()).isEqualTo(LAST_VISITED);

            verify(ownerRepository).findByCompanyIdAndId(COMPANY_ID, OWNER_ID);
            verify(ownerRepository).existsByCompanyIdAndPhoneNumberAndIdNot(COMPANY_ID, PHONE_NUMBER, OWNER_ID);
        }

        @Test
        void update_shouldThrow_whenIdIsNotFound() {
            // GIVEN
            UpdateOwnerRequest request = buildUpdateOwnerRequest();

            when(ownerRepository.findByCompanyIdAndId(COMPANY_ID, NON_EXISTENT_OWNER_ID))
                    .thenReturn(Optional.empty());

            // WHEN & THEN
            assertThatThrownBy(() -> ownerService.update(COMPANY_ID, NON_EXISTENT_OWNER_ID, request))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.OWNER_NOT_FOUND);
                    });

            verify(ownerRepository).findByCompanyIdAndId(COMPANY_ID, NON_EXISTENT_OWNER_ID);
            verify(ownerRepository, never()).existsByCompanyIdAndPhoneNumberAndIdNot(any(), any(), any());
        }

        @Test
        void update_shouldThrow_whenPhoneNumberIsInUse() {
            // GIVEN
            UpdateOwnerRequest request = buildUpdateOwnerRequest();
            Owner existingOwner = TestFixtures.owner();

            when(ownerRepository.findByCompanyIdAndId(COMPANY_ID, OWNER_ID)).thenReturn(Optional.of(existingOwner));
            when(ownerRepository.existsByCompanyIdAndPhoneNumberAndIdNot(COMPANY_ID, PHONE_NUMBER, OWNER_ID))
                    .thenReturn(true);

            // WHEN & THEN
            assertThatThrownBy(() -> ownerService.update(COMPANY_ID, OWNER_ID, request))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.OWNER_PHONE_CONFLICT_ON_UPDATE);
                    });

            assertThat(existingOwner.getFullName()).isEqualTo(OWNER_FULL_NAME);
            verify(ownerRepository).findByCompanyIdAndId(COMPANY_ID, OWNER_ID);
            verify(ownerRepository).existsByCompanyIdAndPhoneNumberAndIdNot(COMPANY_ID, PHONE_NUMBER, OWNER_ID);
        }
    }

    @Nested
    class MarkVisitedTests {

        @Test
        void markVisited_shouldReturnUpdatedOwner() {
            // GIVEN
            when(ownerRepository.findByCompanyIdAndId(COMPANY_ID, OWNER_ID))
                    .thenReturn(Optional.of(TestFixtures.owner()));

            // WHEN
            OwnerResponse response = ownerService.markVisited(COMPANY_ID, OWNER_ID);

            // THEN
            assertThat(response.id()).isEqualTo(OWNER_ID);
            assertThat(response.lastVisited()).isNotNull().isAfter(LAST_VISITED);

            verify(ownerRepository).findByCompanyIdAndId(COMPANY_ID, OWNER_ID);
        }

        @Test
        void markVisited_shouldThrow_whenIdIsNotFound() {
            // GIVEN
            when(ownerRepository.findByCompanyIdAndId(COMPANY_ID, NON_EXISTENT_OWNER_ID))
                    .thenReturn(Optional.empty());

            // WHEN & THEN
            assertThatThrownBy(() -> ownerService.markVisited(COMPANY_ID, NON_EXISTENT_OWNER_ID))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.OWNER_NOT_FOUND);
                    });

            verify(ownerRepository).findByCompanyIdAndId(COMPANY_ID, NON_EXISTENT_OWNER_ID);
        }
    }

    @Nested
    class AssertExistsTests {

        @Test
        void assertExists_shouldNotThrow() {
            // GIVEN
            when(ownerRepository.existsByCompanyIdAndId(COMPANY_ID, OWNER_ID)).thenReturn(true);

            // WHEN & THEN
            assertDoesNotThrow(() -> ownerService.assertExists(COMPANY_ID, OWNER_ID));

            verify(ownerRepository).existsByCompanyIdAndId(COMPANY_ID, OWNER_ID);
        }

        @Test
        void assertExists_shouldThrow() {
            // GIVEN
            when(ownerRepository.existsByCompanyIdAndId(COMPANY_ID, NON_EXISTENT_OWNER_ID)).thenReturn(false);

            // WHEN & THEN
            assertThatThrownBy(() -> ownerService.assertExists(COMPANY_ID, NON_EXISTENT_OWNER_ID))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.OWNER_NOT_FOUND);
                    });

            verify(ownerRepository).existsByCompanyIdAndId(COMPANY_ID, NON_EXISTENT_OWNER_ID);
        }
    }

    @Nested
    class GetByIdTests {

        @Test
        void getById_shouldReturnOwner() {
            // GIVEN
            Owner owner = TestFixtures.owner();
            when(ownerRepository.findByCompanyIdAndId(COMPANY_ID, OWNER_ID)).thenReturn(Optional.of(owner));

            // WHEN
            Owner response = ownerService.getById(COMPANY_ID, OWNER_ID);

            // THEN
            assertThat(response.getId()).isEqualTo(owner.getId());

            verify(ownerRepository).findByCompanyIdAndId(COMPANY_ID, OWNER_ID);
        }

        @Test
        void getById_shouldThrow() {
            // GIVEN
            when(ownerRepository.findByCompanyIdAndId(COMPANY_ID, NON_EXISTENT_OWNER_ID))
                    .thenReturn(Optional.empty());

            // WHEN & THEN
            assertThatThrownBy(() -> ownerService.getById(COMPANY_ID, NON_EXISTENT_OWNER_ID))
                    .isInstanceOf(ResponseStatusException.class)
                    .satisfies(ex -> {
                        ResponseStatusException rse = (ResponseStatusException) ex;
                        assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                        assertThat(rse.getReason()).isEqualTo(ApiMessages.OWNER_NOT_FOUND);
                    });

            verify(ownerRepository).findByCompanyIdAndId(COMPANY_ID, NON_EXISTENT_OWNER_ID);
        }
    }

    private CreateOwnerRequest buildCreateOwnerRequest() {
        return new CreateOwnerRequest(OWNER_FULL_NAME, PHONE_NUMBER, EMAIL, NOTES);
    }

    private UpdateOwnerRequest buildUpdateOwnerRequest() {
        return new UpdateOwnerRequest(OWNER_FULL_NAME_UPDATED, PHONE_NUMBER, EMAIL, NOTES);
    }

}
