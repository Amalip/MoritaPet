package com.moritasoft.morita_pet_crm_api.owners;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.moritasoft.morita_pet_crm_api.companies.CompanyService;
import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;
import com.moritasoft.morita_pet_crm_api.utils.PagedResponse;
import com.moritasoft.morita_pet_crm_api.utils.PaginationSortValidator;
import com.moritasoft.morita_pet_crm_api.utils.RequestSanitizers;

@Service
public class OwnerService {

    private final OwnerRepository ownerRepository;
    private final CompanyService companyService;

    public OwnerService(OwnerRepository ownerRepository, CompanyService companyService) {
        this.ownerRepository = ownerRepository;
        this.companyService = companyService;
    }

    @Transactional
    public OwnerResponse createFromClinicVisit(Long companyId, CreateOwnerRequest request) {
        assertPhoneNumberAvailable(companyId, request.phoneNumber());

        Owner owner = Owner.fromClinicVisit(
                companyService.getReferenceById(companyId),
                request.fullName(),
                request.phoneNumber(),
                request.email(),
                request.notes());

        return OwnerResponse.from(ownerRepository.save(owner));
    }

    @Transactional(readOnly = true)
    public PagedResponse<OwnerResponse> findAll(Long companyId, Pageable pageable) {
        PaginationSortValidator.validate(
                pageable,
                PaginationSortValidator.OWNER_SORT_PROPERTIES);

        Page<OwnerResponse> page = ownerRepository
                .findAllByCompanyId(companyId, pageable)
                .map(OwnerResponse::from);

        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public OwnerResponse findByPhoneNumber(Long companyId, String phoneNumber) {
        Owner owner = findByPhoneNumberOrThrow(
                companyId,
                RequestSanitizers.sanitizePhoneNumber(phoneNumber));

        return OwnerResponse.from(owner);
    }

    @Transactional
    public OwnerResponse update(Long companyId, Long ownerId, UpdateOwnerRequest request) {
        Owner owner = getById(companyId, ownerId);

        assertPhoneNumberAvailable(companyId, request.phoneNumber(), ownerId);

        owner.update(
                request.fullName(),
                request.phoneNumber(),
                request.email(),
                request.notes());

        return OwnerResponse.from(owner);
    }

    @Transactional
    public OwnerResponse markVisited(Long companyId, Long ownerId) {
        Owner owner = getById(companyId, ownerId);

        owner.markVisited(Instant.now());
        return OwnerResponse.from(owner);
    }

    public Owner getById(Long companyId, Long ownerId) {
        return ownerRepository.findByCompanyIdAndId(companyId, ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        ApiMessages.OWNER_NOT_FOUND));
    }

    public void assertExists(Long companyId, Long ownerId) {
        if (!ownerRepository.existsByCompanyIdAndId(companyId, ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    ApiMessages.OWNER_NOT_FOUND);
        }
    }

    private Owner findByPhoneNumberOrThrow(Long companyId, String phoneNumber) {
        return ownerRepository.findByCompanyIdAndPhoneNumber(companyId, phoneNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        ApiMessages.OWNER_NOT_FOUND_BY_PHONE));
    }

    private void assertPhoneNumberAvailable(Long companyId, String phoneNumber) {
        if (ownerRepository.existsByCompanyIdAndPhoneNumber(companyId, phoneNumber)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    ApiMessages.OWNER_PHONE_CONFLICT);
        }
    }

    private void assertPhoneNumberAvailable(Long companyId, String phoneNumber, Long ownerId) {
        if (ownerRepository.existsByCompanyIdAndPhoneNumberAndIdNot(companyId, phoneNumber, ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    ApiMessages.OWNER_PHONE_CONFLICT_ON_UPDATE);
        }
    }
}
