package com.moritasoft.morita_pet_crm_api.pets;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.moritasoft.morita_pet_crm_api.owners.Owner;
import com.moritasoft.morita_pet_crm_api.owners.OwnerRepository;

import java.util.List;

@Service
public class PetService {

    private final PetRepository petRepository;
    private final OwnerRepository ownerRepository;

    public PetService(PetRepository petRepository, OwnerRepository ownerRepository) {
        this.petRepository = petRepository;
        this.ownerRepository = ownerRepository;
    }

    @Transactional
    public PetResponse create(CreatePetRequest request) {
        Owner owner = findOwnerByIdOrThrow(request.ownerId());

        if (petRepository.existsByNameAndOwnerId(request.name(), request.ownerId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una mascota registrada con ese nombre para este dueño");
        }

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

        Owner owner = findOwnerByIdOrThrow(request.ownerId());

        if (petRepository.existsByNameAndOwnerIdAndIdNot(request.name(), request.ownerId(), id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una mascota registrada con ese nombre para este dueño");
        }

        pet.update(
                request.name(),
                request.species(),
                request.breed(),
                request.birthDate(),
                owner);

        return PetResponse.from(pet);
    }

    @Transactional(readOnly = true)
    public PetResponse findById(Long id) {
        return PetResponse.from(findPetByIdOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<PetResponse> findByOwner(Long ownerId) {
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

    private Owner findOwnerByIdOrThrow(Long ownerId) {
        return ownerRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró el dueño con el ID proporcionado"));
    }
}