package com.book.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.function.Function;

@Component
public class JwtUtil {

    // Base64-encoded secret key (same as used in User-auth-service)
    private static final String SECRET_KEY = "c29oYWlsU2lySXNCdWlsZGluZ0FNaWNyb3NlcnZpY2VCYXNlZERpZ2l0YWxMaWJyYXJ5UHJvamVjdEluc2hhQWxsYWhfQW1lZW5fMTIzNDU2";

    // Token validity duration (e.g. 10 hours)
    private static final long TOKEN_VALIDITY = 10 * 60 * 60 * 1000;

    // 🔐 Key object
    private Key getSignInKey() {
        return Keys.hmacShaKeyFor(java.util.Base64.getDecoder().decode(SECRET_KEY));
    }

    // 📤 Generate JWT (optional, mostly used in Auth-service)
    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + TOKEN_VALIDITY))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    // ✅ Extract username from token
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // 🛠️ Extract custom claims
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    // 🔐 Token validation: user match & expiry check
    public boolean validateToken(String token, String username) {
        try {
            final String extractedUsername = extractUsername(token);
            return extractedUsername.equals(username) && !isTokenExpired(token);
        } catch (Exception e) {
            System.err.println("[JWT ERROR] Validation failed: " + e.getMessage());
            return false;
        }
    }

    // 🔎 Check if token is expired
    private boolean isTokenExpired(String token) {
        final Date expiration = extractClaim(token, Claims::getExpiration);
        return expiration.before(new Date());
    }

    // 🔓 Extract all claims safely
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
