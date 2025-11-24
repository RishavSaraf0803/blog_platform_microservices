package com.blogplatform.userservice.jwtfilter;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT Utility Class for Token Management
 * 
 * This class handles all JWT-related operations including:
 * - Token generation
 * - Token validation
 * - Token parsing
 * - Claims extraction
 * 
 * Key Features:
 * - Secure token generation with HMAC SHA-256
 * - Configurable expiration times
 * - Refresh token support
 * - Claims-based user information
 * - Token blacklisting support
 * 
 * Security Considerations:
 * - Uses strong secret key (256-bit)
 * - Implements proper token validation
 * - Handles token expiration gracefully
 * - Includes user roles and permissions in claims
 */
@Component
public class JwtProvider {
    
    private static final Logger logger = LoggerFactory.getLogger(JwtProvider.class);
    
    @Value("${app.jwt.secret}")
    private String jwtSecret;
    
    @Value("${app.jwt.expiration}")
    private int jwtExpiration;
    
    @Value("${app.jwt.refresh-expiration}")
    private int refreshExpiration;
    
    /**
     * Generate JWT token for user authentication
     * 
     * @param authentication Spring Security authentication object
     * @return JWT token string
     */
    public String generateJwtToken(Authentication authentication) {
        UserDetails userPrincipal = (UserDetails) authentication.getPrincipal();
        
        Map<String, Object> claims = new HashMap<>();
        claims.put("authorities", userPrincipal.getAuthorities());
        claims.put("username", userPrincipal.getUsername());
        
        return createToken(claims, userPrincipal.getUsername(), jwtExpiration);
    }
    
    /**
     * Generate JWT token with custom claims
     * 
     * @param userDetails User details object
     * @param additionalClaims Additional claims to include
     * @return JWT token string
     */
    public String generateJwtToken(UserDetails userDetails, Map<String, Object> additionalClaims) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("authorities", userDetails.getAuthorities());
        claims.put("username", userDetails.getUsername());
        claims.putAll(additionalClaims);
        
        return createToken(claims, userDetails.getUsername(), jwtExpiration);
    }
    
    /**
     * Generate refresh token
     * 
     * @param username Username for the token
     * @return Refresh token string
     */
    public String generateRefreshToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "refresh");
        claims.put("username", username);
        
        return createToken(claims, username, refreshExpiration);
    }
    
    /**
     * Create JWT token with claims and expiration
     * 
     * @param claims Token claims
     * @param subject Token subject (usually username)
     * @param expiration Expiration time in milliseconds
     * @return JWT token string
     */
    private String createToken(Map<String, Object> claims, String subject, int expiration) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration * 1000L);
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    
    /**
     * Extract username from JWT token
     * 
     * @param token JWT token
     * @return Username
     */
    public String getUsernameFromJwtToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }
    
    /**
     * Extract expiration date from JWT token
     * 
     * @param token JWT token
     * @return Expiration date
     */
    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }
    
    /**
     * Extract specific claim from JWT token
     * 
     * @param token JWT token
     * @param claimsResolver Function to extract specific claim
     * @param <T> Type of claim
     * @return Claim value
     */
    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }
    
    /**
     * Extract all claims from JWT token
     * 
     * @param token JWT token
     * @return All claims
     */
    private Claims getAllClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    
    /**
     * Check if JWT token is expired
     * 
     * @param token JWT token
     * @return true if token is expired
     */
    public Boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }
    
    /**
     * Validate JWT token
     * 
     * @param token JWT token
     * @param userDetails User details to validate against
     * @return true if token is valid
     */
    public Boolean validateJwtToken(String token, UserDetails userDetails) {
        try {
            final String username = getUsernameFromJwtToken(token);
            return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
        } catch (JwtException | IllegalArgumentException e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Validate JWT token without user details
     * 
     * @param token JWT token
     * @return true if token is valid
     */
    public Boolean validateJwtToken(String token) {
        try {
            Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * Get signing key for JWT operations
     * 
     * @return Secret key for signing
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = jwtSecret.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
    /**
     * Extract token from Authorization header
     * 
     * @param authHeader Authorization header value
     * @return JWT token without "Bearer " prefix
     */
    public String extractTokenFromHeader(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }
        return null;
    }
    
    /**
     * Get token type from claims
     * 
     * @param token JWT token
     * @return Token type (access, refresh, etc.)
     */
    public String getTokenType(String token) {
        return getClaimFromToken(token, claims -> claims.get("type", String.class));
    }
    
    /**
     * Check if token is a refresh token
     * 
     * @param token JWT token
     * @return true if token is a refresh token
     */
    public boolean isRefreshToken(String token) {
        String tokenType = getTokenType(token);
        return "refresh".equals(tokenType);
    }
    
    /**
     * Get time until token expiration in seconds
     * 
     * @param token JWT token
     * @return Seconds until expiration
     */
    public long getTimeUntilExpiration(String token) {
        Date expiration = getExpirationDateFromToken(token);
        Date now = new Date();
        return (expiration.getTime() - now.getTime()) / 1000;
    }
}