package com.moritasoft.morita_pet_crm_api.pets;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.moritasoft.morita_pet_crm_api.owners.Owner;
import com.moritasoft.morita_pet_crm_api.owners.OwnerService;
import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;
import com.moritasoft.morita_pet_crm_api.utils.PagedResponse;
import com.moritasoft.morita_pet_crm_api.utils.PaginationSortValidator;

@Service
public class PetService {

    private final PetRepository petRepository;
    private final OwnerService ownerService;

    public PetService(PetRepository petRepository, OwnerService ownerService) {
        this.petRepository = petRepository;
        this.ownerService = ownerService;
    }

    @Transactional
    public PetResponse create(Long companyId, CreatePetRequest request) {
        Owner owner = ownerService.getById(companyId, request.ownerId());

        assertNameAvailable(owner.getId(), request.name());

        Pet pet = new Pet(
                request.name(),
                request.species(),
                request.breed(),
                request.birthDate(),
                owner);

        return PetResponse.from(petRepository.save(pet));
    }

    @Transactional
    public PetResponse update(Long companyId, Long petId, UpdatePetRequest request) {
        Pet pet = findByIdOrThrow(companyId, petId);

        assertNameAvailable(pet.getOwner().getId(), request.name(), petId);

        pet.update(
                request.name(),
                request.species(),
                request.breed(),
                request.birthDate());

        return PetResponse.from(pet);
    }

    @Transactional(readOnly = true)
    public PetResponse findById(Long companyId, Long petId) {
        return PetResponse.from(findByIdOrThrow(companyId, petId));
    }

    @Transactional(readOnly = true)
    public PagedResponse<PetResponse> findByOwner(Long companyId, Long ownerId, Pageable pageable) {
        PaginationSortValidator.validate(
                pageable,
                PaginationSortValidator.PET_SORT_PROPERTIES);
        ownerService.assertExists(companyId, ownerId);

        Page<PetResponse> page = petRepository
            .findByOwnerCompanyIdAndOwnerId(companyId, ownerId, pageable)
            .map(PetResponse::from);

        return PagedResponse.from(page);
    }

    @Transactional(readOnly = true)
    public PagedResponse<PetResponse> findAll(Long companyId, Pageable pageable) {
        PaginationSortValidator.validate(
                pageable,
                PaginationSortValidator.PET_SORT_PROPERTIES);

        Page<PetResponse> page = petRepository
            .findAllByOwnerCompanyId(companyId, pageable)
            .map(PetResponse::from);

        return PagedResponse.from(page);
    }

    private Pet findByIdOrThrow(Long companyId, Long petId) {
        return petRepository.findByOwnerCompanyIdAndId(companyId, petId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        ApiMessages.PET_NOT_FOUND));
    }

    private void assertNameAvailable(Long ownerId, String name) {
        if (petRepository.existsByOwnerIdAndName(ownerId, name)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    ApiMessages.PET_NAME_CONFLICT);
        }
    }

    private void assertNameAvailable(Long ownerId, String name, Long petId) {
        if (petRepository.existsByOwnerIdAndNameAndIdNot(ownerId, name, petId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    ApiMessages.PET_NAME_CONFLICT);
        }
    }
}
