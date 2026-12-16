package com.springboot.pharmaos.pharmaos_backend.security;


import com.springboot.pharmaos.pharmaos_backend.entity.UserRole;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.HexFormat;
import java.util.UUID;

@Component
public class JwtUtil {

    private final Key key;
    private final long accessTokenExpirationMs;

    public JwtUtil(
            @Value("${jwt.secret:PharmaOSSuperSecretKeyForJWTSigningAndVerification20261204}") String secret,
            @Value("${jwt.access-expiration-ms:1800000}") long accessTokenExpirationMs) { // 30 mins
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpirationMs = accessTokenExpirationMs;
    }

    // Generate Short-Lived Access Token
    public String generateAccessToken(String userId, UserRole role, String accountStatus) {
        return Jwts.builder()
                .setSubject(userId)
                .claim("role", role.name())
                .claim("accountStatus", accountStatus)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + accessTokenExpirationMs))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    // Generate Raw Refresh Token (UUID string)
    public String generateRefreshToken() {
        return UUID.randomUUID().toString() + "-" + System.currentTimeMillis();
    }

    // Compute SHA-256 Hash of Refresh Token for Database Storage
    public String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm unavailable", e);
        }
    }

    public String extractUserId(String token) {
        return getClaims(token).getSubject();
    }

    public String extractRole(String token) {
        return getClaims(token).get("role", String.class);
    }

    public String extractAccountStatus(String token) {
        return getClaims(token).get("accountStatus", String.class);
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    private Claims getClaims(String token) {
        return Jwts.parser()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public long getAccessTokenExpirationMs() {
        return accessTokenExpirationMs;
    }
}