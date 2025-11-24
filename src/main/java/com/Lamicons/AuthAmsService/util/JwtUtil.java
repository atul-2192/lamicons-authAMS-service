package com.Lamicons.AuthAmsService.util;

import com.Lamicons.AuthAmsService.entity.Role;
import com.Lamicons.AuthAmsService.exception.AuthenticationException;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Utility class for JWT token operations.
 * Handles token generation, validation, and claim extraction.
 */
@Component
@Slf4j
public class JwtUtil {

    private final SecretKey key;
    private final int accessTokenExpirySeconds;
    private final int refreshTokenExpirySeconds;

    public JwtUtil(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-expiry-seconds}") int accessTokenExpirySeconds,
            @Value("${jwt.refresh-token-expiry-seconds}") int refreshTokenExpirySeconds) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes());
        this.accessTokenExpirySeconds = accessTokenExpirySeconds;
        this.refreshTokenExpirySeconds = refreshTokenExpirySeconds;
    }

    /**
     * Generate access token for user authentication
     */
    public String generateAccessToken(UUID userId, String email, String universityId, 
                                     String name, Set<Role> roles, UUID studentId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId.toString());
        claims.put("email", email);
        claims.put("universityId", universityId);
        claims.put("name", name);
        claims.put("roles", roles.stream().map(Role::name).collect(Collectors.toList()));
        if (studentId != null) {
            claims.put("studentId", studentId.toString());
        }
        
        return createToken(claims, email, accessTokenExpirySeconds);
    }

    /**
     * Generate refresh token
     */
    public String generateRefreshToken(UUID userId, String email) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId.toString());
        claims.put("type", "refresh");
        
        return createToken(claims, email, refreshTokenExpirySeconds);
    }

    /**
     * Create JWT token with claims and expiry
     */
    private String createToken(Map<String, Object> claims, String subject, int expirySeconds) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirySeconds * 1000L);
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(key)
                .compact();
    }

    /**
     * Extract username from token
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extract user ID from token
     */
    public UUID extractUserId(String token) {
        String userIdStr = extractClaim(token, claims -> claims.get("userId", String.class));
        return UUID.fromString(userIdStr);
    }

    /**
     * Extract student ID from token (if present)
     */
    public UUID extractStudentId(String token) {
        String studentIdStr = extractClaim(token, claims -> claims.get("studentId", String.class));
        return studentIdStr != null ? UUID.fromString(studentIdStr) : null;
    }

    /**
     * Extract user roles from token
     */
    @SuppressWarnings("unchecked")
    public Set<Role> extractRoles(String token) {
        List<String> roleNames = extractClaim(token, claims -> claims.get("roles", List.class));
        return roleNames.stream()
                .map(Role::valueOf)
                .collect(Collectors.toSet());
    }

    /**
     * Extract authorities for Spring Security
     */
    public Collection<GrantedAuthority> extractAuthorities(String token) {
        return extractRoles(token).stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.name()))
                .collect(Collectors.toList());
    }

    /**
     * Extract expiration date from token
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Extract expiration as LocalDateTime
     */
    public LocalDateTime extractExpirationAsLocalDateTime(String token) {
        Date expiration = extractExpiration(token);
        return expiration.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
    }

    /**
     * Extract specific claim from token
     */
    public <T> T extractClaim(String token, java.util.function.Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Extract all claims from token
     */
    private Claims extractAllClaims(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (ExpiredJwtException e) {
            log.error("JWT token is expired: {}", e.getMessage());
            throw new AuthenticationException("JWT token is expired");
        } catch (UnsupportedJwtException e) {
            log.error("JWT token is unsupported: {}", e.getMessage());
            throw new AuthenticationException("JWT token is unsupported");
        } catch (MalformedJwtException e) {
            log.error("JWT token is malformed: {}", e.getMessage());
            throw new AuthenticationException("JWT token is malformed");
        } catch (SecurityException e) {
            log.error("JWT signature validation failed: {}", e.getMessage());
            throw new AuthenticationException("JWT signature validation failed");
        } catch (IllegalArgumentException e) {
            log.error("JWT token compact of handler are invalid: {}", e.getMessage());
            throw new AuthenticationException("JWT token compact of handler are invalid");
        }
    }

    /**
     * Check if token is expired
     */
    public Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Validate token
     */
    public Boolean validateToken(String token, String username) {
        final String tokenUsername = extractUsername(token);
        return (tokenUsername.equals(username) && !isTokenExpired(token));
    }

    /**
     * Validate refresh token
     */
    public Boolean validateRefreshToken(String token) {
        try {
            Claims claims = extractAllClaims(token);
            String type = claims.get("type", String.class);
            return "refresh".equals(type) && !isTokenExpired(token);
        } catch (Exception e) {
            log.error("Refresh token validation failed: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Get access token expiry in seconds
     */
    public int getAccessTokenExpirySeconds() {
        return accessTokenExpirySeconds;
    }

    /**
     * Get refresh token expiry in seconds
     */
    public int getRefreshTokenExpirySeconds() {
        return refreshTokenExpirySeconds;
    }
}