package com.moritasoft.morita_pet_crm_api.pets;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PetRepository extends JpaRepository<Pet, Long> {

    Optional<Pet> findByOwnerCompanyIdAndId(Long companyId, Long petId);

    Page<Pet> findByOwnerCompanyIdAndOwnerId(Long companyId, Long ownerId, Pageable pageable);

    Page<Pet> findAllByOwnerCompanyId(Long companyId, Pageable pageable);

    boolean existsByOwnerIdAndName(Long ownerId, String name);

    boolean existsByOwnerIdAndNameAndIdNot(Long ownerId, String name, Long petId);

}
