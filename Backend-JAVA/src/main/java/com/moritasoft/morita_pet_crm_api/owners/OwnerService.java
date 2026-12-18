package com.moritasoft.morita_pet_crm_api.owners;

import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;
import com.moritasoft.morita_pet_crm_api.utils.RequestSanitizers;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class OwnerService {

    private final OwnerRepository ownerRepository;

    public OwnerService(OwnerRepository ownerRepository) {
        this.ownerRepository = ownerRepository;
    }

    @Transactional
    public OwnerResponse createFromClinicVisit(CreateOwnerRequest request) {
        assertPhoneNumberAvailable(request.phoneNumber());

        Owner owner = Owner.fromClinicVisit(
                request.fullName(),
                request.phoneNumber(),
                request.email(),
                request.notes());

        return OwnerResponse.from(ownerRepository.save(owner));
    }

    @Transactional(readOnly = true)
    public List<OwnerResponse> findAll() {
        return ownerRepository.findAll()
                .stream()
                .map(OwnerResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public OwnerResponse findOwnerByPhoneNumber(String phoneNumber) {
        Owner owner = findOwnerByPhoneNumberOrThrow(RequestSanitizers.sanitizePhoneNumber(phoneNumber));

        return OwnerResponse.from(owner);
    }

    @Transactional
    public OwnerResponse update(Long id, UpdateOwnerRequest request) {
        Owner owner = findOwnerByIdOrThrow(id);

        assertPhoneNumberAvailable(request.phoneNumber(), id);

        owner.update(
                request.fullName(),
                request.phoneNumber(),
                request.email(),
                request.notes());

        return OwnerResponse.from(owner);
    }

    @Transactional
    public OwnerResponse markVisited(Long id) {
        Owner owner = findOwnerByIdOrThrow(id);

        owner.markVisited(Instant.now());
        return OwnerResponse.from(owner);
    }

    public Owner findOwnerByIdOrThrow(Long ownerId) {
        return ownerRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        ApiMessages.OWNER_NOT_FOUND));
    }

    public void assertOwnerExistsById(Long ownerId) {
        boolean exists = ownerRepository.existsById(ownerId);
        if (!exists) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    ApiMessages.OWNER_NOT_FOUND);
        }
    }

    private Owner findOwnerByPhoneNumberOrThrow(String phoneNumber) {
        return ownerRepository.findByPhoneNumber(phoneNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        ApiMessages.OWNER_NOT_FOUND_BY_PHONE));
    }

    private void assertPhoneNumberAvailable(String phoneNumber) {
        if (ownerRepository.existsByPhoneNumber(phoneNumber)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    ApiMessages.OWNER_PHONE_CONFLICT);
        }
    }

    private void assertPhoneNumberAvailable(String phoneNumber, Long id) {
        if (ownerRepository.existsByPhoneNumberAndIdNot(phoneNumber, id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    ApiMessages.OWNER_PHONE_CONFLICT_ON_UPDATE);
        }
    }
}