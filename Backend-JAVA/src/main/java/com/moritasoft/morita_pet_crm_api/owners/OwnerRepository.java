package com.moritasoft.morita_pet_crm_api.owners;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OwnerRepository extends JpaRepository<Owner, Long> {

    List<Owner> findByCompanyId(Long companyId);

    Optional<Owner> findByCompanyIdAndId(Long companyId, Long ownerId);

    Optional<Owner> findByCompanyIdAndPhoneNumber(Long companyId, String phoneNumber);

    boolean existsByCompanyIdAndId(Long companyId, Long ownerId);

    boolean existsByCompanyIdAndPhoneNumber(Long companyId, String phoneNumber);

    boolean existsByCompanyIdAndPhoneNumberAndIdNot(Long companyId, String phoneNumber, Long ownerId);

}
