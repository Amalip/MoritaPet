package com.moritasoft.morita_pet_crm_api.auth;

import static com.moritasoft.morita_pet_crm_api.TestFixtures.USER_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.USERNAME;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;

import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.moritasoft.morita_pet_crm_api.users.Role;
import com.moritasoft.morita_pet_crm_api.utils.SecurityConstants;

public final class TestSecurityUtils {

    private TestSecurityUtils() {
    }

    public static RequestPostProcessor authenticatedUser(Long companyId) {
        return authenticatedUser(USER_ID, companyId, USERNAME, Role.ADMIN);
    }

    public static RequestPostProcessor authenticatedUser(
            Long userId, Long companyId, String username, Role role) {
        AuthenticatedUser principal = new AuthenticatedUser(userId, companyId, username, role);
        var authorities = List.of(
                new SimpleGrantedAuthority(SecurityConstants.ROLE_AUTHORITY_PREFIX + role.name()));
        var auth = new UsernamePasswordAuthenticationToken(principal, null, authorities);
        return authentication(auth);
    }
}
