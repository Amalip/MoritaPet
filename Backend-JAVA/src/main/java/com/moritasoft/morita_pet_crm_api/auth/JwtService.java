package com.moritasoft.morita_pet_crm_api.auth;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.moritasoft.morita_pet_crm_api.users.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.JWT_COMPANY_ID_CLAIM;
import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.JWT_EXPIRATION_MS_PROPERTY;
import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.JWT_ROLE_CLAIM;
import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.JWT_SECRET_PROPERTY;
import static com.moritasoft.morita_pet_crm_api.utils.SecurityConstants.JWT_USER_ID_CLAIM;

@Service
public class JwtService {

    private final SecretKey signingKey;
    private final long expirationMs;

    public JwtService(
            @Value(JWT_SECRET_PROPERTY) String secret,
            @Value(JWT_EXPIRATION_MS_PROPERTY) long expirationMs) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    public String generateToken(User user) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
                .subject(user.getUsername())
                .claim(JWT_USER_ID_CLAIM, user.getId())
                .claim(JWT_COMPANY_ID_CLAIM, user.getCompany().getId())
                .claim(JWT_ROLE_CLAIM, user.getRole().name())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey)
                .compact();
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public long getExpirationMs() {
        return expirationMs;
    }
}
