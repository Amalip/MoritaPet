package com.moritasoft.morita_pet_crm_api.owners;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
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
import com.moritasoft.morita_pet_crm_api.companies.CompanyService;
import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;

@ExtendWith(MockitoExtension.class)
class OwnerServiceTest {

    @Mock
    private OwnerRepository ownerRepository;

    @Mock
    private CompanyService companyService;

    @InjectMocks
    private OwnerService ownerService;

    private static final Long COMPANY_ID = 100L;
    private static final Long OWNER_ID = 1L;
    private static final Long NON_EXISTENT_OWNER_ID = 999L;
    private static final String FULL_NAME = "Amalip";
    private static final String FULL_NAME_UPDATED = FULL_NAME + " UPDATED";
    private static final String PHONE_NUMBER = "+1234567890";
    private static final String UNSANITIZED_PHONE_NUMBER = "+ 123-456-7890 ";
    private static final String EMAIL = "amalip@example.com";
    private static final String NOTES = "Some notes";
    private static final Instant LAST_VISITED = Instant.parse("2026-02-15T15:30:00Z");

    @Test
    void createFromClinicVisit_shouldSaveOwnerWithLastVisited_whenPhoneIsUnique() {
        // GIVEN
        CreateOwnerRequest request = buildCreateOwnerRequest();

        when(ownerRepository.existsByCompanyIdAndPhoneNumber(COMPANY_ID, PHONE_NUMBER)).thenReturn(false);
        when(companyService.getReferenceById(COMPANY_ID)).thenReturn(buildCompany());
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

    @Test
    void findAll_shouldReturnOwnersList() {
        // GIVEN
        List<Owner> list = List.of(buildOwner());

        when(ownerRepository.findByCompanyId(COMPANY_ID)).thenReturn(list);

        // WHEN
        List<OwnerResponse> response = ownerService.findAll(COMPANY_ID);

        // THEN
        assertThat(response).hasSize(1);
        assertThat(response.getFirst().id()).isEqualTo(list.getFirst().getId());

        verify(ownerRepository).findByCompanyId(COMPANY_ID);
    }

    @Test
    void findAll_shouldReturnEmptyOwnersList() {
        // GIVEN
        when(ownerRepository.findByCompanyId(COMPANY_ID)).thenReturn(List.of());

        // WHEN
        List<OwnerResponse> response = ownerService.findAll(COMPANY_ID);

        // THEN
        assertThat(response).isEmpty();

        verify(ownerRepository).findByCompanyId(COMPANY_ID);
    }

    @Test
    void findByPhoneNumber_shouldReturnOwner() {
        // GIVEN
        Owner foundOwner = buildOwner();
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
        Owner foundOwner = buildOwner();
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

    @Test
    void update_shouldReturnUpdatedOwner() {
        // GIVEN
        UpdateOwnerRequest request = buildUpdateOwnerRequest();

        when(ownerRepository.findByCompanyIdAndId(COMPANY_ID, OWNER_ID)).thenReturn(Optional.of(buildOwner()));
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
        Owner existingOwner = buildOwner();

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

        assertThat(existingOwner.getFullName()).isEqualTo(FULL_NAME);
        verify(ownerRepository).findByCompanyIdAndId(COMPANY_ID, OWNER_ID);
        verify(ownerRepository).existsByCompanyIdAndPhoneNumberAndIdNot(COMPANY_ID, PHONE_NUMBER, OWNER_ID);
    }

    @Test
    void markVisited_shouldReturnUpdatedOwner() {
        // GIVEN
        when(ownerRepository.findByCompanyIdAndId(COMPANY_ID, OWNER_ID)).thenReturn(Optional.of(buildOwner()));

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

    @Test
    void getById_shouldReturnOwner() {
        // GIVEN
        Owner owner = buildOwner();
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

    // #region BUILDERS

    private Company buildCompany() {
        Company company = new Company("Morita Pet", "morita-pet", null, "#1E293B", "#38BDF8", true);
        ReflectionTestUtils.setField(company, "id", COMPANY_ID);
        return company;
    }

    private Owner buildOwner() {
        Owner owner = new Owner(buildCompany(), FULL_NAME, PHONE_NUMBER, EMAIL, NOTES, LAST_VISITED);
        ReflectionTestUtils.setField(owner, "id", OWNER_ID);
        return owner;
    }

    private CreateOwnerRequest buildCreateOwnerRequest() {
        return new CreateOwnerRequest(FULL_NAME, PHONE_NUMBER, EMAIL, NOTES);
    }

    private UpdateOwnerRequest buildUpdateOwnerRequest() {
        return new UpdateOwnerRequest(FULL_NAME_UPDATED, PHONE_NUMBER, EMAIL, NOTES);
    }

    // #endregion
}
