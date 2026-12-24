package com.moritasoft.morita_pet_crm_api.auth;

import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.BEARER_PREFIX;
import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.JWT_COMPANY_ID_CLAIM;
import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.JWT_ROLE_CLAIM;
import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.JWT_USER_ID_CLAIM;
import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.ROLE_AUTHORITY_PREFIX;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.COMPANY_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.USER_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.USERNAME;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.moritasoft.morita_pet_crm_api.users.Role;
import com.moritasoft.morita_pet_crm_api.users.AuthenticationState;
import com.moritasoft.morita_pet_crm_api.users.UserRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;

@ExtendWith(MockitoExtension.class)
class JwtAuthenticationFilterTest {

    private static final String TOKEN = "valid.jwt.token";

    @Mock
    private JwtService jwtService;

    @Mock
    private Claims claims;

    @Mock
    private UserRepository userRepository;

    @Mock
    private FilterChain filterChain;

    @InjectMocks
    private JwtAuthenticationFilter filter;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilter_shouldContinueWithoutAuthentication_whenAuthorizationHeaderIsMissing() throws Exception {
        // GIVEN
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();

        // WHEN
        filter.doFilter(request, response, filterChain);

        // THEN
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verifyNoInteractions(jwtService);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilter_shouldContinueWithoutAuthentication_whenBearerPrefixIsMissing() throws Exception {
        // GIVEN
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, "Basic " + TOKEN);
        MockHttpServletResponse response = new MockHttpServletResponse();

        // WHEN
        filter.doFilter(request, response, filterChain);

        // THEN
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verifyNoInteractions(jwtService);
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilter_shouldAuthenticate_whenTokenIsValid() throws Exception {
        // GIVEN
        MockHttpServletRequest request = bearerRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        when(jwtService.extractAllClaims(TOKEN)).thenReturn(claims);
        when(claims.get(JWT_USER_ID_CLAIM, Number.class)).thenReturn(USER_ID);
        when(claims.get(JWT_COMPANY_ID_CLAIM, Number.class)).thenReturn(COMPANY_ID);
        when(claims.get(JWT_ROLE_CLAIM, String.class)).thenReturn(Role.STAFF.name());
        when(userRepository.findAuthenticationStateById(USER_ID)).thenReturn(Optional.of(
                new AuthenticationState(
                        USER_ID,
                        USERNAME,
                        Role.ADMIN,
                        true,
                        COMPANY_ID,
                        true)));

        // WHEN
        filter.doFilter(request, response, filterChain);

        // THEN
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        assertThat(authentication).isNotNull();
        assertThat(authentication.getPrincipal()).isInstanceOfSatisfying(
                AuthenticatedUser.class,
                principal -> {
                    assertThat(principal.userId()).isEqualTo(USER_ID);
                    assertThat(principal.companyId()).isEqualTo(COMPANY_ID);
                    assertThat(principal.username()).isEqualTo(USERNAME);
                    assertThat(principal.role()).isEqualTo(Role.ADMIN);
                });
        assertThat(authentication.getAuthorities())
                .extracting(Object::toString)
                .containsExactly(ROLE_AUTHORITY_PREFIX + Role.ADMIN.name());
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilter_shouldClearContextAndContinue_whenUserDoesNotExist() throws Exception {
        // GIVEN
        MockHttpServletRequest request = bearerRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        setExistingAuthentication();
        when(jwtService.extractAllClaims(TOKEN)).thenReturn(claims);
        when(claims.get(JWT_USER_ID_CLAIM, Number.class)).thenReturn(USER_ID);
        when(claims.get(JWT_COMPANY_ID_CLAIM, Number.class)).thenReturn(COMPANY_ID);
        when(claims.get(JWT_ROLE_CLAIM, String.class)).thenReturn(Role.ADMIN.name());
        when(userRepository.findAuthenticationStateById(USER_ID)).thenReturn(Optional.empty());

        // WHEN
        filter.doFilter(request, response, filterChain);

        // THEN
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilter_shouldClearContextAndContinue_whenUserIsInactive() throws Exception {
        // GIVEN
        MockHttpServletRequest request = bearerRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        setExistingAuthentication();
        mockValidClaims();
        when(userRepository.findAuthenticationStateById(USER_ID)).thenReturn(Optional.of(
                new AuthenticationState(
                        USER_ID,
                        USERNAME,
                        Role.ADMIN,
                        false,
                        COMPANY_ID,
                        true)));

        // WHEN
        filter.doFilter(request, response, filterChain);

        // THEN
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilter_shouldClearContextAndContinue_whenCompanyIsInactive() throws Exception {
        // GIVEN
        MockHttpServletRequest request = bearerRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        setExistingAuthentication();
        mockValidClaims();
        when(userRepository.findAuthenticationStateById(USER_ID)).thenReturn(Optional.of(
                new AuthenticationState(
                        USER_ID,
                        USERNAME,
                        Role.ADMIN,
                        true,
                        COMPANY_ID,
                        false)));

        // WHEN
        filter.doFilter(request, response, filterChain);

        // THEN
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilter_shouldClearContextAndContinue_whenTokenIsInvalid() throws Exception {
        // GIVEN
        MockHttpServletRequest request = bearerRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        setExistingAuthentication();
        when(jwtService.extractAllClaims(TOKEN)).thenThrow(new JwtException("Invalid token"));

        // WHEN
        filter.doFilter(request, response, filterChain);

        // THEN
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    @Test
    void doFilter_shouldClearContextAndContinue_whenClaimsAreIncomplete() throws Exception {
        // GIVEN
        MockHttpServletRequest request = bearerRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        setExistingAuthentication();
        when(jwtService.extractAllClaims(TOKEN)).thenReturn(claims);

        // WHEN
        filter.doFilter(request, response, filterChain);

        // THEN
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
        verify(filterChain).doFilter(request, response);
    }

    private MockHttpServletRequest bearerRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(HttpHeaders.AUTHORIZATION, BEARER_PREFIX + TOKEN);
        return request;
    }

    private void mockValidClaims() {
        when(jwtService.extractAllClaims(TOKEN)).thenReturn(claims);
        when(claims.get(JWT_USER_ID_CLAIM, Number.class)).thenReturn(USER_ID);
        when(claims.get(JWT_COMPANY_ID_CLAIM, Number.class)).thenReturn(COMPANY_ID);
        when(claims.get(JWT_ROLE_CLAIM, String.class)).thenReturn(Role.ADMIN.name());
    }

    private void setExistingAuthentication() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("existing", null));
    }
}
