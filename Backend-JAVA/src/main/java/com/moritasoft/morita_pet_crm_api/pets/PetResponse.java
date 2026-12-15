package com.moritasoft.morita_pet_crm_api.pets;

import java.time.Instant;
import java.time.LocalDate;

public record PetResponse(
        Long id,
        Long ownerId,
        String name,
        String species,
        String breed,
        LocalDate birthDate,
        Instant createdAt
    ) {

        public static PetResponse from(Pet pet) {
            return new PetResponse(
                pet.getId(),
                pet.getOwner().getId(),
                pet.getName(),
                pet.getSpecies(),
                pet.getBreed(),
                pet.getBirthDate(),
                pet.getCreatedAt()
            );
        }

}
