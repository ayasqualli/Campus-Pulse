package com.campusepulse.campus_pulse.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.nio.charset.StandardCharsets;

@Service
public class JwtService {

    private final SecretKey signingKey;

    public JwtService(@org.springframework.beans.factory.annotation.Value("${campus.jwt.secret:}") String secret) {
        if (secret.isBlank()) {
            // Local sessions expire on restart unless a persistent secret is configured.
            signingKey = Jwts.SIG.HS256.key().build();
        } else {
            signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        }
    }

    private SecretKey getSigningKey() { return signingKey; }

    public String generateToken(String email) {

        long currentTime = System.currentTimeMillis();

        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date(currentTime))
                .expiration(new Date(currentTime + 86400000))
                .signWith(getSigningKey())
                .compact();
    }
    public String extractEmail(String token) {

        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }
    public boolean isTokenValid(String token, String email) {

        String tokenEmail = extractEmail(token);

        return tokenEmail.equals(email);
    }
}