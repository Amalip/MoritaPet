package com.moritasoft.morita_pet_crm_api.pets;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PetRepository extends JpaRepository<Pet, Long> {

    Optional<Pet> findByOwnerCompanyIdAndId(Long companyId, Long petId);

    List<Pet> findByOwnerCompanyIdAndOwnerId(Long companyId, Long ownerId);

    boolean existsByOwnerIdAndName(Long ownerId, String name);

    boolean existsByOwnerIdAndNameAndIdNot(Long ownerId, String name, Long petId);

}
