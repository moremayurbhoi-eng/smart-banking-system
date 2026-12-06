package com.smartbank.security;

import com.smartbank.model.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    @Value("${app.jwt.secret}") private String secret;
    @Value("${app.jwt.expiry-minutes}") private long expiryMinutes;

    private SecretKey key() { return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); }

    public String generate(User u) {
        return Jwts.builder().subject(u.getEmail()).claim("role", u.getRole())
            .issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + expiryMinutes * 60_000))
            .signWith(key()).compact();
    }
    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key()).build().parseSignedClaims(token).getPayload();
    }
}
