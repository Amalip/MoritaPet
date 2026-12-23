package com.moritasoft.morita_pet_crm_api.auth;

import static com.moritasoft.morita_pet_crm_api.TestFixtures.COMPANY_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.JWT_EXPIRATION_MS;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.USER_ID;
import static com.moritasoft.morita_pet_crm_api.TestFixtures.USERNAME;
import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.JWT_COMPANY_ID_CLAIM;
import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.JWT_ROLE_CLAIM;
import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.JWT_USER_ID_CLAIM;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Date;

import org.junit.jupiter.api.Test;

import com.moritasoft.morita_pet_crm_api.TestFixtures;
import com.moritasoft.morita_pet_crm_api.users.Role;
import com.moritasoft.morita_pet_crm_api.users.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;

class JwtServiceTest {

    private static final String SECRET =
            "test-secret-key-that-is-at-least-32-bytes-long";
    private static final String OTHER_SECRET =
            "another-test-secret-key-at-least-32-bytes";

    @Test
    void generateToken_shouldReturnClaims_whenUserIsValid() {
        // GIVEN
        JwtService jwtService = new JwtService(SECRET, JWT_EXPIRATION_MS);
        User user = TestFixtures.activeUser(TestFixtures.activeCompany());

        // WHEN
        String token = jwtService.generateToken(user);
        Claims claims = jwtService.extractAllClaims(token);

        // THEN
        assertThat(claims.getSubject()).isEqualTo(USERNAME);
        assertThat(claims.get(JWT_USER_ID_CLAIM, Number.class).longValue()).isEqualTo(USER_ID);
        assertThat(claims.get(JWT_COMPANY_ID_CLAIM, Number.class).longValue()).isEqualTo(COMPANY_ID);
        assertThat(claims.get(JWT_ROLE_CLAIM, String.class)).isEqualTo(Role.ADMIN.name());
        assertThat(claims.getExpiration()).isAfter(new Date());
    }

    @Test
    void extractAllClaims_shouldThrowJwtException_whenTokenWasSignedWithAnotherKey() {
        // GIVEN
        JwtService jwtService = new JwtService(SECRET, JWT_EXPIRATION_MS);
        JwtService otherJwtService = new JwtService(OTHER_SECRET, JWT_EXPIRATION_MS);
        String token = jwtService.generateToken(
                TestFixtures.activeUser(TestFixtures.activeCompany()));

        // WHEN & THEN
        assertThatThrownBy(() -> otherJwtService.extractAllClaims(token))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void extractAllClaims_shouldThrowJwtException_whenTokenWasAltered() {
        // GIVEN
        JwtService jwtService = new JwtService(SECRET, JWT_EXPIRATION_MS);
        String token = jwtService.generateToken(
                TestFixtures.activeUser(TestFixtures.activeCompany()));
        String[] segments = token.split("\\.");
        char replacement = segments[2].charAt(0) == 'A' ? 'B' : 'A';
        segments[2] = replacement + segments[2].substring(1);
        String alteredToken = String.join(".", segments);

        // WHEN & THEN
        assertThatThrownBy(() -> jwtService.extractAllClaims(alteredToken))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void extractAllClaims_shouldThrowExpiredJwtException_whenTokenIsExpired() {
        // GIVEN
        JwtService jwtService = new JwtService(SECRET, -1_000L);
        String token = jwtService.generateToken(
                TestFixtures.activeUser(TestFixtures.activeCompany()));

        // WHEN & THEN
        assertThatThrownBy(() -> jwtService.extractAllClaims(token))
                .isInstanceOf(ExpiredJwtException.class);
    }
}
