package com.moritasoft.morita_pet_crm_api.pets;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.moritasoft.morita_pet_crm_api.owners.Owner;
import com.moritasoft.morita_pet_crm_api.owners.OwnerService;

import java.util.List;

@Service
public class PetService {

    private final PetRepository petRepository;
    private final OwnerService ownerService;

    public PetService(PetRepository petRepository, OwnerService ownerService) {
        this.petRepository = petRepository;
        this.ownerService = ownerService;
    }

    @Transactional
    public PetResponse create(CreatePetRequest request) {
        Owner owner = ownerService.findOwnerByIdOrThrow(request.ownerId());

       assertPetNameAvailable(request.name(), owner.getId());

        Pet pet = new Pet(
                request.name(),
                request.species(),
                request.breed(),
                request.birthDate(),
                owner);

        return PetResponse.from(petRepository.save(pet));
    }

    @Transactional
    public PetResponse update(Long id, UpdatePetRequest request) {
        Pet pet = findPetByIdOrThrow(id);

        assertPetNameAvailable(request.name(), pet.getOwner().getId(), id);

        pet.update(
                request.name(),
                request.species(),
                request.breed(),
                request.birthDate());

        return PetResponse.from(pet);
    }

    @Transactional(readOnly = true)
    public PetResponse findById(Long id) {
        return PetResponse.from(findPetByIdOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<PetResponse> findByOwner(Long ownerId) {
        ownerService.assertOwnerExistsById(ownerId);

        return petRepository.findByOwnerId(ownerId)
                .stream()
                .map(PetResponse::from)
                .toList();
    }

    private Pet findPetByIdOrThrow(Long id) {
        return petRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró la mascota con el ID proporcionado"));
    }

    private void assertPetNameAvailable(String name, Long ownerId) {
        if (petRepository.existsByNameAndOwnerId(name, ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una mascota registrada con ese nombre para este dueño");
        }
    }

    private void assertPetNameAvailable(String name, Long ownerId, Long id) {
        if (petRepository.existsByNameAndOwnerIdAndIdNot(name, ownerId, id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una mascota registrada con ese nombre para este dueño");
        }
    }
}