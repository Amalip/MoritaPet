package com.moritasoft.morita_pet_crm_api.users;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {
    
    @EntityGraph(attributePaths = "company")
    Optional<User> findByUsername(String username);

    @EntityGraph(attributePaths = "company")
    Optional<User> findWithCompanyById(Long id);

    @Query("""
            select new com.moritasoft.morita_pet_crm_api.users.AuthenticationState(
                u.id, u.username, u.role, u.active, u.company.id, u.company.active)
            from User u
            where u.id = :userId
            """)
    Optional<AuthenticationState> findAuthenticationStateById(@Param("userId") Long userId);

    Page<User> findAllByCompanyId(Long companyId, Pageable pageable);

}
