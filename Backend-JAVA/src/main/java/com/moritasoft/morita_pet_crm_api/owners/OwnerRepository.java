package com.moritasoft.morita_pet_crm_api.owners;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OwnerRepository extends JpaRepository<Owner, Long> {

    Page<Owner> findAllByCompanyId(Long companyId, Pageable pageable);

    Optional<Owner> findByCompanyIdAndId(Long companyId, Long ownerId);

    Optional<Owner> findByCompanyIdAndPhoneNumber(Long companyId, String phoneNumber);

    boolean existsByCompanyIdAndId(Long companyId, Long ownerId);

    boolean existsByCompanyIdAndPhoneNumber(Long companyId, String phoneNumber);

    boolean existsByCompanyIdAndPhoneNumberAndIdNot(Long companyId, String phoneNumber, Long ownerId);


}
