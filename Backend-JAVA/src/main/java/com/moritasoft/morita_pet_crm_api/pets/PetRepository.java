package com.moritasoft.morita_pet_crm_api.pets;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PetRepository extends JpaRepository<Pet, Long> {
    boolean existsByNameAndOwnerId(String name, Long ownerId);

    boolean existsByNameAndOwnerIdAndIdNot(String name, Long ownerId, Long id);

    List<Pet> findByOwnerId(Long ownerId);
    
}
