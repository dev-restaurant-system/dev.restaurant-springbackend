package com.somnath.Admin_Panel_Rita.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger; // Import the logger
import org.slf4j.LoggerFactory; // Import the logger factory
import java.util.Arrays; // Needed for Arrays.copyOfRange/toString

@Component
public class JwtUtil {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class); // Initialize logger

    @Value("${jwt.secret}")
    private String base64Secret;

    private SecretKey secretKey;

    private final long EXPIRATION_TIME = 1000L * 60 * 60 * 24 * 7; // 7 days (use 'L' for long literal)

    @PostConstruct
    public void init() {
        try {
            byte[] decodedKey = Base64.getDecoder().decode(base64Secret);
            this.secretKey = Keys.hmacShaKeyFor(decodedKey);
            logger.info("JWTUtil: SecretKey initialized. Decoded key bytes (first 10): {}", Arrays.copyOfRange(decodedKey, 0, Math.min(decodedKey.length, 10))); // Log part of the decoded key
            logger.debug("JWTUtil: Full decoded key bytes: {}", Arrays.toString(decodedKey)); // Debug level for full key
        } catch (IllegalArgumentException e) {
            logger.error("JWTUtil: Error decoding Base64 secret. Ensure 'jwt.secret' is a valid Base64 string.", e);
        }
    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Boolean isTokenExpired(String token) {
        Date expiration = extractExpiration(token);
        boolean expired = expiration.before(new Date());
        if (expired) {
            logger.warn("JWT: Token expired at {}. Current time: {}. Difference: {} ms.", expiration, new Date(), new Date().getTime() - expiration.getTime());
        }
        return expired;
    }

    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        userDetails.getAuthorities().stream()
                .filter(a -> a.getAuthority().startsWith("ROLE_"))
                .findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", ""))
                .ifPresent(role -> claims.put("role", role));
        String token = createToken(claims, userDetails.getUsername());
        logger.debug("JWT: Generated token for user {}: {}", userDetails.getUsername(), token); // Log the generated token
        return token;
    }

    public String generateToken(String subject, String role) {
        Map<String, Object> claims = new HashMap<>();
        if (role != null && !role.isEmpty()) {
            claims.put("role", role);
        }
        String token = createToken(claims, subject);
        logger.debug("JWT: Generated token for subject {} with role {}: {}", subject, role, token); // Log the generated token
        return token;
    }

    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(secretKey, SignatureAlgorithm.HS512)
                .compact();
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        try {
            final String username = extractUsername(token); // This call might throw exceptions too
            boolean isValid = (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
            if (!isValid) {
                logger.warn("JWT: Token validation failed for user '{}'. Username match: {}, Expired: {}. Token: {}",
                        username, username.equals(userDetails.getUsername()), isTokenExpired(token), token);
            }
            return isValid;
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            logger.warn("JWT: Validation failed - Token expired for user '{}'. Details: {}", userDetails.getUsername(), e.getMessage());
            return false;
        } catch (io.jsonwebtoken.SignatureException e) {
            logger.error("JWT: Validation failed - Invalid signature! This often means a key mismatch. Token intended for user '{}'. Details: {}", userDetails.getUsername(), e.getMessage());
            return false;
        } catch (io.jsonwebtoken.MalformedJwtException e) {
            logger.error("JWT: Validation failed - Malformed JWT. Token intended for user '{}'. Details: {}", userDetails.getUsername(), e.getMessage());
            return false;
        } catch (Exception e) { // Catch any other unexpected JWT related exceptions
            logger.error("JWT: Validation failed - Unexpected error during token parsing/validation for user '{}'. Details: {}", userDetails.getUsername(), e.getMessage(), e);
            return false;
        }
    }
}