package com.messagingsystem.security;

import com.messagingsystem.entity.UserEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.function.Function;

// Creates and validates JWT access tokens. Tokens carry the user's phone number as the subject
// so {@link org.springframework.security.core.userdetails.UserDetailsService} can reload the user.
@Service
public class JwtService {

    private final SecretKey secretKey;
    private final long expirationMs;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration-ms}") long expirationMs) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "JWT secret is missing. Set the JWT_SECRET environment variable (or jwt.secret) "
                            + "to a strong value — never commit production secrets to git.");
        }
        // 64 hex chars => 32 bytes (good for HS256). Otherwise use a UTF-8 string of at least 32 characters.
        byte[] keyBytes = secret.length() == 64 && secret.matches("[0-9a-fA-F]+")
                ? hexToBytes(secret)
                : secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException(
                    "JWT secret is too short for HS256 (need at least 32 bytes). "
                            + "Use 64 hex characters from: openssl rand -hex 32");
        }
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        this.expirationMs = expirationMs;
    }

    private static byte[] hexToBytes(String hex) {
        int n = hex.length() / 2;
        byte[] out = new byte[n];
        for (int i = 0; i < n; i++) {
            int j = i * 2;
            out[i] = (byte) Integer.parseInt(hex.substring(j, j + 2), 16);
        }
        return out;
    }

    public String generateToken(UserEntity user) {
        Date now = new Date();
        Date exp = new Date(now.getTime() + expirationMs);
        return Jwts.builder()
                .subject(user.getPhoneNo())
                .claim("uid", user.getUserId())
                .issuedAt(now)
                .expiration(exp)
                .signWith(secretKey)
                .compact();
    }

    public String extractPhone(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        String phone = extractPhone(token);
        return phone.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    private <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return resolver.apply(claims);
    }
}
