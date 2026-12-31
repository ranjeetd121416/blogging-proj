package com.ranjeet.blogging_proj.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

@Service
public class JwtService {
    private final SecretKey signingKey;
    private final JwtParser parser;
    private final long expiration;

    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration}") long expiration) {
        if (expiration <= 0) {
            throw new IllegalArgumentException("JWT expiration must be positive");
        }
        // Reject invalid/weak keys at startup, rather than when the first user logs in.
        this.signingKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.parser = Jwts.parser().verifyWith(signingKey).build();
        this.expiration = expiration;
    }

    public String generateToken(String email) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date(now))
                .expiration(new Date(Math.addExact(now, expiration)))
                .signWith(signingKey)
                .compact();
    }

    public String extractUsername(String token) {
        // Parsing verifies the signature and expiry before returning any claims.
        Claims claims = parser.parseSignedClaims(token).getPayload();
        String subject = claims.getSubject();
        if (claims.getExpiration() == null || subject == null || subject.isBlank()) {
            throw new JwtException("Required token claims are missing");
        }
        return subject;
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            return extractUsername(token).equals(userDetails.getUsername());
        } catch (JwtException | IllegalArgumentException ex) {
            return false;
        }
    }
}
