package com.moritasoft.morita_pet_crm_api.users;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    
    @EntityGraph(attributePaths = "company")
    Optional<User> findByUsername(String username);

    Page<User> findAllByCompanyId(Long companyId, Pageable pageable);

}
