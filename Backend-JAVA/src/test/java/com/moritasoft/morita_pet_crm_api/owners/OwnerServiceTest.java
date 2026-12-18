package com.moritasoft.morita_pet_crm_api.owners;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;

import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class OwnerServiceTest {

    @Mock
    private OwnerRepository ownerRepository;

    @InjectMocks
    private OwnerService ownerService;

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

        when(ownerRepository.existsByPhoneNumber(PHONE_NUMBER)).thenReturn(false);
        when(ownerRepository.save(any(Owner.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // WHEN
        OwnerResponse response = ownerService.createFromClinicVisit(request);

        // THEN
        assertThat(response.fullName()).isEqualTo(request.fullName());
        assertThat(response.lastVisited()).isNotNull();

        verify(ownerRepository).existsByPhoneNumber(PHONE_NUMBER);
        verify(ownerRepository).save(any(Owner.class));
    }

    @Test
    void createFromClinicVisit_shouldThrow_whenPhoneIsInUse() {
        // GIVEN
        CreateOwnerRequest request = buildCreateOwnerRequest();

        when(ownerRepository.existsByPhoneNumber(PHONE_NUMBER)).thenReturn(true);

        // WHEN & THEN
        assertThatThrownBy(() -> ownerService.createFromClinicVisit(request))
                .isInstanceOf(ResponseStatusException.class).satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(rse.getReason()).isEqualTo(ApiMessages.OWNER_PHONE_CONFLICT);
                });

        verify(ownerRepository).existsByPhoneNumber(PHONE_NUMBER);
        verify(ownerRepository, never()).save(any());

    }

    @Test
    void findAll_shouldReturnOwnersList() {
        // GIVEN
        List<Owner> list = List.of(buildOwner());

        when(ownerRepository.findAll()).thenReturn(list);

        // WHEN
        List<OwnerResponse> response = ownerService.findAll();

        // THEN
        assertThat(response).hasSize(1);
        assertThat(response.getFirst().id()).isEqualTo(list.getFirst().getId());

        verify(ownerRepository).findAll();
    }

    @Test
    void findAll_shouldReturnEmptyOwnersList() {
        // GIVEN
        when(ownerRepository.findAll()).thenReturn(List.of());

        // WHEN
        List<OwnerResponse> response = ownerService.findAll();

        // THEN
        assertThat(response).isEmpty();

        verify(ownerRepository).findAll();
    }

    @Test
    void findOwnerByPhoneNumber_shouldReturnOwner() {
        // GIVEN
        Owner foundOwner = buildOwner();
        when(ownerRepository.findByPhoneNumber(PHONE_NUMBER)).thenReturn(Optional.of(foundOwner));

        // WHEN
        OwnerResponse response = ownerService.findOwnerByPhoneNumber(PHONE_NUMBER);

        // THEN
        assertThat(response.id()).isEqualTo(foundOwner.getId());

        verify(ownerRepository).findByPhoneNumber(PHONE_NUMBER);
    }

    @Test
    void findOwnerByPhoneNumber_shouldReturnOwner_whenPhoneIsNotSanitized() {
        // GIVEN
        Owner foundOwner = buildOwner();
        when(ownerRepository.findByPhoneNumber(PHONE_NUMBER)).thenReturn(Optional.of(foundOwner));

        // WHEN
        OwnerResponse response = ownerService.findOwnerByPhoneNumber(UNSANITIZED_PHONE_NUMBER);

        // THEN
        assertThat(response.id()).isEqualTo(foundOwner.getId());

        verify(ownerRepository).findByPhoneNumber(PHONE_NUMBER);
    }

    @Test
    void findOwnerByPhoneNumber_shouldThrow() {
        // GIVEN
        when(ownerRepository.findByPhoneNumber(PHONE_NUMBER)).thenReturn(Optional.empty());

        // WHEN & THEN
        assertThatThrownBy(() -> ownerService.findOwnerByPhoneNumber(PHONE_NUMBER))
                .isInstanceOf(ResponseStatusException.class).satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(rse.getReason()).isEqualTo(ApiMessages.OWNER_NOT_FOUND_BY_PHONE);
                });

        verify(ownerRepository).findByPhoneNumber(PHONE_NUMBER);
    }

    @Test
    void update_shouldReturnUpdatedOwner() {
        // GIVEN
        UpdateOwnerRequest request = buildUpdateOwnerRequest();

        when(ownerRepository.findById(OWNER_ID)).thenReturn(Optional.of(buildOwner()));
        when(ownerRepository.existsByPhoneNumberAndIdNot(PHONE_NUMBER, OWNER_ID)).thenReturn(false);

        // WHEN
        OwnerResponse response = ownerService.update(OWNER_ID, request);

        // THEN
        assertThat(response.fullName()).isEqualTo(request.fullName());

        verify(ownerRepository).findById(OWNER_ID);
        verify(ownerRepository).existsByPhoneNumberAndIdNot(PHONE_NUMBER, OWNER_ID);
        assertThat(response.lastVisited()).isEqualTo(LAST_VISITED);
    }

    @Test
    void update_shouldThrow_whenIdIsNotFound() {
        // GIVEN
        UpdateOwnerRequest request = buildUpdateOwnerRequest();

        when(ownerRepository.findById(NON_EXISTENT_OWNER_ID)).thenReturn(Optional.empty());

        // WHEN & THEN
        assertThatThrownBy(() -> ownerService.update(NON_EXISTENT_OWNER_ID, request))
                .isInstanceOf(ResponseStatusException.class).satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(rse.getReason()).isEqualTo(ApiMessages.OWNER_NOT_FOUND);
                });

        verify(ownerRepository).findById(NON_EXISTENT_OWNER_ID);
        verify(ownerRepository, never()).existsByPhoneNumberAndIdNot(any(), any());
    }

    @Test
    void update_shouldThrow_whenPhoneNumberIsInUse() {
        // GIVEN
        UpdateOwnerRequest request = buildUpdateOwnerRequest();

        when(ownerRepository.findById(OWNER_ID)).thenReturn(Optional.of(buildOwner()));
        when(ownerRepository.existsByPhoneNumberAndIdNot(PHONE_NUMBER, OWNER_ID)).thenReturn(true);

        // WHEN & THEN
        assertThatThrownBy(() -> ownerService.update(OWNER_ID, request))
                .isInstanceOf(ResponseStatusException.class).satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
                    assertThat(rse.getReason()).isEqualTo(ApiMessages.OWNER_PHONE_CONFLICT_ON_UPDATE);
                });

        verify(ownerRepository).existsByPhoneNumberAndIdNot(PHONE_NUMBER, OWNER_ID);
    }

    @Test
    void markVisited_shouldReturnUpdatedOwner() {
        // GIVEN
        when(ownerRepository.findById(OWNER_ID)).thenReturn(Optional.of(buildOwner()));

        // WHEN
        OwnerResponse response = ownerService.markVisited(OWNER_ID);

        // THEN
        assertThat(response.id()).isEqualTo(OWNER_ID);
        assertThat(response.lastVisited()).isNotNull().isAfter(LAST_VISITED);

        verify(ownerRepository).findById(OWNER_ID);
    }

    @Test
    void markVisited_shouldThrow_whenIdIsNotFound() {
        // GIVEN
        when(ownerRepository.findById(NON_EXISTENT_OWNER_ID)).thenReturn(Optional.empty());

        // WHEN & THEN
        assertThatThrownBy(() -> ownerService.markVisited(NON_EXISTENT_OWNER_ID))
                .isInstanceOf(ResponseStatusException.class).satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(rse.getReason()).isEqualTo(ApiMessages.OWNER_NOT_FOUND);
                });

        verify(ownerRepository).findById(NON_EXISTENT_OWNER_ID);
    }

    @Test
    void assertOwnerExistsById_shouldNotThrow() {
        // GIVEN
        when(ownerRepository.existsById(OWNER_ID)).thenReturn(true);

        // WHEN & THEN
        assertDoesNotThrow(() -> ownerService.assertOwnerExistsById(OWNER_ID));

        verify(ownerRepository).existsById(OWNER_ID);
    }

    @Test
    void assertOwnerExistsById_shouldThrow() {
        // GIVEN
        when(ownerRepository.existsById(NON_EXISTENT_OWNER_ID)).thenReturn(false);

        // WHEN & THEN
        assertThatThrownBy(() -> ownerService.assertOwnerExistsById(NON_EXISTENT_OWNER_ID))
                .isInstanceOf(ResponseStatusException.class).satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(rse.getReason()).isEqualTo(ApiMessages.OWNER_NOT_FOUND);
                });

        verify(ownerRepository).existsById(NON_EXISTENT_OWNER_ID);
    }

    @Test
    void findOwnerByIdOrThrow_shouldReturnOwner() {
        // GIVEN
        Owner owner = buildOwner();
        when(ownerRepository.findById(OWNER_ID)).thenReturn(Optional.of(owner));

        // WHEN
        Owner response = ownerService.findOwnerByIdOrThrow(OWNER_ID);

        // THEN
        assertThat(response.getId()).isEqualTo(owner.getId());

        verify(ownerRepository).findById(OWNER_ID);
    }

    @Test
    void findOwnerByIdOrThrow_shouldThrow() {
        // GIVEN
        when(ownerRepository.findById(NON_EXISTENT_OWNER_ID)).thenReturn(Optional.empty());

        // WHEN & THEN
        assertThatThrownBy(() -> ownerService.findOwnerByIdOrThrow(NON_EXISTENT_OWNER_ID))
                .isInstanceOf(ResponseStatusException.class).satisfies(ex -> {
                    ResponseStatusException rse = (ResponseStatusException) ex;
                    assertThat(rse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(rse.getReason()).isEqualTo(ApiMessages.OWNER_NOT_FOUND);
                });

        verify(ownerRepository).findById(NON_EXISTENT_OWNER_ID);
    }

    // #region BUILDERS

    private CreateOwnerRequest buildCreateOwnerRequest() {
        return new CreateOwnerRequest(
                FULL_NAME,
                PHONE_NUMBER,
                EMAIL,
                NOTES);
    }

    private Owner buildOwner() {
        Owner owner = new Owner(FULL_NAME, PHONE_NUMBER, EMAIL, NOTES, LAST_VISITED);
        ReflectionTestUtils.setField(owner, "id", OWNER_ID);

        return owner;
    }

    private UpdateOwnerRequest buildUpdateOwnerRequest() {
        return new UpdateOwnerRequest(FULL_NAME_UPDATED, PHONE_NUMBER, EMAIL, NOTES);
    }

    // #endregion

}
