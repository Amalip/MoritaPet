package com.moritasoft.morita_pet_crm_api.auth;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.moritasoft.morita_pet_crm_api.users.Role;
import com.moritasoft.morita_pet_crm_api.users.AuthenticationState;
import com.moritasoft.morita_pet_crm_api.users.UserRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.BEARER_PREFIX;
import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.JWT_COMPANY_ID_CLAIM;
import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.JWT_ROLE_CLAIM;
import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.JWT_USER_ID_CLAIM;
import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.ROLE_AUTHORITY_PREFIX;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(BEARER_PREFIX.length());

        try {
            Claims claims = jwtService.extractAllClaims(token);

            Long userId = claims.get(JWT_USER_ID_CLAIM, Number.class).longValue();
            Long companyId = claims.get(JWT_COMPANY_ID_CLAIM, Number.class).longValue();
            Role.valueOf(claims.get(JWT_ROLE_CLAIM, String.class));

            AuthenticationState state = userRepository.findAuthenticationStateById(userId)
                    .orElse(null);

            if (state == null
                    || !state.active()
                    || !state.companyActive()
                    || !companyId.equals(state.companyId())) {
                SecurityContextHolder.clearContext();
                filterChain.doFilter(request, response);
                return;
            }

            Role role = state.role();
            AuthenticatedUser principal = new AuthenticatedUser(
                    state.userId(),
                    state.companyId(),
                    state.username(),
                    role);
            var authorities = List.of(new SimpleGrantedAuthority(ROLE_AUTHORITY_PREFIX + role.name()));

            var authentication = new UsernamePasswordAuthenticationToken(principal, null, authorities);
            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (JwtException | NullPointerException | IllegalArgumentException ex) {
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
