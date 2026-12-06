
package com.ecommerce.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.List;

@Service
public class JwtService {

    private final SecretKey secretKey;

    public JwtService(@Value("${jwt.secret}") String secretKey) {

        byte[] keyBytes = Decoders.BASE64.decode(secretKey);

        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUserEmail(Claims claims) {

        String email = claims.getSubject();

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "JWT subject is missing"
            );
        }

        return email;
    }

    public Long extractUserId(Claims claims) {

        Object userIdClaim = claims.get("userId");

        if (!(userIdClaim instanceof Number userId)) {
            throw new IllegalArgumentException(
                    "Invalid or missing user ID in JWT"
            );
        }

        long id = userId.longValue();

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "Invalid user ID in JWT"
            );
        }

        return id;
    }

    public List<String> extractRoles(Claims claims) {

        Object rolesClaim = claims.get("roles");

        if (!(rolesClaim instanceof List<?> roles) || roles.isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid or missing roles in JWT"
            );
        }

        return roles.stream()
                .map(role -> {

                    if (!(role instanceof String roleName) ||
                            roleName.isBlank()) {

                        throw new IllegalArgumentException(
                                "Invalid role found in JWT"
                        );
                    }

                    return roleName.startsWith("ROLE_")
                            ? roleName.substring(5)
                            : roleName;
                })
                .toList();
    }
}
