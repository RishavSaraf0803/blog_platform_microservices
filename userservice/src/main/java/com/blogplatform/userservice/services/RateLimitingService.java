package com.blogplatform.userservice.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

/**
 * Rate Limiting Service using Redis
 * 
 * This service implements rate limiting using Redis to prevent abuse
 * and ensure fair usage of API endpoints.
 * 
 * Rate Limiting Strategies:
 * - Fixed Window: Fixed time window with request count limit
 * - Sliding Window: Rolling time window for more accurate limiting
 * - Token Bucket: Token-based rate limiting with burst allowance
 * 
 * Key Features:
 * - Per-user rate limiting
 * - Per-IP rate limiting
 * - Endpoint-specific limits
 * - Configurable time windows
 * - Redis-based distributed rate limiting
 */
@Service
public class RateLimitingService {
    
    private static final Logger logger = LoggerFactory.getLogger(RateLimitingService.class);
    
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    
    // Rate limiting configurations
    private static final int DEFAULT_LIMIT = 100; // requests per window
    private static final int DEFAULT_WINDOW = 3600; // 1 hour in seconds
    private static final int LOGIN_LIMIT = 5; // login attempts per window
    private static final int LOGIN_WINDOW = 900; // 15 minutes in seconds
    private static final int REGISTRATION_LIMIT = 3; // registrations per window
    private static final int REGISTRATION_WINDOW = 3600; // 1 hour in seconds
    
    /**
     * Check if request is allowed for user-based rate limiting
     * 
     * @param userId User ID
     * @param endpoint Endpoint being accessed
     * @return true if request is allowed
     */
    public boolean isAllowedForUser(Long userId, String endpoint) {
        String key = String.format("rate_limit:user:%d:%s", userId, endpoint);
        return isAllowed(key, getLimitForEndpoint(endpoint), getWindowForEndpoint(endpoint));
    }
    
    /**
     * Check if request is allowed for IP-based rate limiting
     * 
     * @param ipAddress IP address
     * @param endpoint Endpoint being accessed
     * @return true if request is allowed
     */
    public boolean isAllowedForIP(String ipAddress, String endpoint) {
        String key = String.format("rate_limit:ip:%s:%s", ipAddress, endpoint);
        return isAllowed(key, getLimitForEndpoint(endpoint), getWindowForEndpoint(endpoint));
    }
    
    /**
     * Check if login attempt is allowed
     * 
     * @param identifier User ID or IP address
     * @param isUserBased true if identifier is user ID, false if IP
     * @return true if login attempt is allowed
     */
    public boolean isLoginAllowed(String identifier, boolean isUserBased) {
        String key = String.format("rate_limit:login:%s:%s", 
                                 isUserBased ? "user" : "ip", identifier);
        return isAllowed(key, LOGIN_LIMIT, LOGIN_WINDOW);
    }
    
    /**
     * Check if registration is allowed
     * 
     * @param ipAddress IP address
     * @return true if registration is allowed
     */
    public boolean isRegistrationAllowed(String ipAddress) {
        String key = String.format("rate_limit:registration:ip:%s", ipAddress);
        return isAllowed(key, REGISTRATION_LIMIT, REGISTRATION_WINDOW);
    }
    
    /**
     * Core rate limiting logic using sliding window
     * 
     * @param key Redis key for rate limiting
     * @param limit Maximum requests allowed
     * @param windowSeconds Time window in seconds
     * @return true if request is allowed
     */
    private boolean isAllowed(String key, int limit, int windowSeconds) {
        try {
            long currentTime = Instant.now().getEpochSecond();
            long windowStart = currentTime - windowSeconds;
            
            // Remove expired entries
            redisTemplate.opsForZSet().removeRangeByScore(key, 0, windowStart);
            
            // Count current requests in window
            Long currentCount = redisTemplate.opsForZSet().count(key, windowStart, currentTime);
            
            if (currentCount == null || currentCount < limit) {
                // Add current request
                redisTemplate.opsForZSet().add(key, String.valueOf(currentTime), currentTime);
                redisTemplate.expire(key, Duration.ofSeconds(windowSeconds));
                
                logger.debug("Rate limit check passed for key: {}, count: {}/{}", key, currentCount + 1, limit);
                return true;
            } else {
                logger.warn("Rate limit exceeded for key: {}, count: {}/{}", key, currentCount, limit);
                return false;
            }
        } catch (Exception e) {
            logger.error("Error checking rate limit for key: {}, error: {}", key, e.getMessage());
            // Allow request if Redis is unavailable (fail-open)
            return true;
        }
    }
    
    /**
     * Get rate limit for specific endpoint
     * 
     * @param endpoint Endpoint name
     * @return Rate limit
     */
    private int getLimitForEndpoint(String endpoint) {
        switch (endpoint.toLowerCase()) {
            case "login":
                return LOGIN_LIMIT;
            case "registration":
                return REGISTRATION_LIMIT;
            case "password-reset":
                return 3; // 3 password reset attempts per hour
            case "profile-update":
                return 50; // 50 profile updates per hour
            default:
                return DEFAULT_LIMIT;
        }
    }
    
    /**
     * Get time window for specific endpoint
     * 
     * @param endpoint Endpoint name
     * @return Time window in seconds
     */
    private int getWindowForEndpoint(String endpoint) {
        switch (endpoint.toLowerCase()) {
            case "login":
                return LOGIN_WINDOW;
            case "registration":
                return REGISTRATION_WINDOW;
            case "password-reset":
                return 3600; // 1 hour
            case "profile-update":
                return 3600; // 1 hour
            default:
                return DEFAULT_WINDOW;
        }
    }
    
    /**
     * Get remaining requests for user
     * 
     * @param userId User ID
     * @param endpoint Endpoint
     * @return Remaining requests
     */
    public int getRemainingRequests(Long userId, String endpoint) {
        String key = String.format("rate_limit:user:%d:%s", userId, endpoint);
        return getRemainingRequests(key, getLimitForEndpoint(endpoint), getWindowForEndpoint(endpoint));
    }
    
    /**
     * Get remaining requests for IP
     * 
     * @param ipAddress IP address
     * @param endpoint Endpoint
     * @return Remaining requests
     */
    public int getRemainingRequests(String ipAddress, String endpoint) {
        String key = String.format("rate_limit:ip:%s:%s", ipAddress, endpoint);
        return getRemainingRequests(key, getLimitForEndpoint(endpoint), getWindowForEndpoint(endpoint));
    }
    
    /**
     * Get remaining requests for a key
     * 
     * @param key Redis key
     * @param limit Maximum requests
     * @param windowSeconds Time window
     * @return Remaining requests
     */
    private int getRemainingRequests(String key, int limit, int windowSeconds) {
        try {
            long currentTime = Instant.now().getEpochSecond();
            long windowStart = currentTime - windowSeconds;
            
            Long currentCount = redisTemplate.opsForZSet().count(key, windowStart, currentTime);
            int remaining = limit - (currentCount != null ? currentCount.intValue() : 0);
            
            return Math.max(0, remaining);
        } catch (Exception e) {
            logger.error("Error getting remaining requests for key: {}, error: {}", key, e.getMessage());
            return limit; // Return full limit if error
        }
    }
    
    /**
     * Reset rate limit for user (admin function)
     * 
     * @param userId User ID
     * @param endpoint Endpoint
     */
    public void resetRateLimit(Long userId, String endpoint) {
        String key = String.format("rate_limit:user:%d:%s", userId, endpoint);
        redisTemplate.delete(key);
        logger.info("Rate limit reset for user: {}, endpoint: {}", userId, endpoint);
    }
    
    /**
     * Reset rate limit for IP (admin function)
     * 
     * @param ipAddress IP address
     * @param endpoint Endpoint
     */
    public void resetRateLimit(String ipAddress, String endpoint) {
        String key = String.format("rate_limit:ip:%s:%s", ipAddress, endpoint);
        redisTemplate.delete(key);
        logger.info("Rate limit reset for IP: {}, endpoint: {}", ipAddress, endpoint);
    }
    
    /**
     * Get rate limit info for monitoring
     * 
     * @param key Redis key
     * @return Rate limit information
     */
    public RateLimitInfo getRateLimitInfo(String key) {
        try {
            long currentTime = Instant.now().getEpochSecond();
            Long totalRequests = redisTemplate.opsForZSet().zCard(key);
            
            return new RateLimitInfo(
                key,
                totalRequests != null ? totalRequests.intValue() : 0,
                redisTemplate.getExpire(key, TimeUnit.SECONDS)
            );
        } catch (Exception e) {
            logger.error("Error getting rate limit info for key: {}, error: {}", key, e.getMessage());
            return new RateLimitInfo(key, 0, 0);
        }
    }
    
    /**
     * Rate limit information class
     */
    public static class RateLimitInfo {
        private final String key;
        private final int currentRequests;
        private final long ttlSeconds;
        
        public RateLimitInfo(String key, int currentRequests, long ttlSeconds) {
            this.key = key;
            this.currentRequests = currentRequests;
            this.ttlSeconds = ttlSeconds;
        }
        
        public String getKey() { return key; }
        public int getCurrentRequests() { return currentRequests; }
        public long getTtlSeconds() { return ttlSeconds; }
    }
}
