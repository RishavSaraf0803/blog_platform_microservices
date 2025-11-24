package com.blogplatform.userservice.controller;

import com.blogplatform.userservice.jwtfilter.JwtProvider;
import com.blogplatform.userservice.messages.LoginForm;
import com.blogplatform.userservice.messages.SignUpForm;
import com.blogplatform.userservice.messages.JwtResponse;
import com.blogplatform.userservice.model.BlogUser;
import com.blogplatform.userservice.model.Role;
import com.blogplatform.userservice.model.RoleName;
import com.blogplatform.userservice.repositroy.BlogUserRepository;
import com.blogplatform.userservice.repositroy.RoleRepository;
import com.blogplatform.userservice.services.RateLimitingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Enhanced Authentication Controller with OAuth 2.0 and JWT Support
 * 
 * This controller handles all authentication-related endpoints including:
 * - Local user registration and login
 * - JWT token management
 * - Password reset functionality
 * - Account verification
 * - Rate limiting integration
 * 
 * Key Features:
 * - OAuth 2.0 integration
 * - JWT access and refresh tokens
 * - Rate limiting protection
 * - Role-based responses
 * - Comprehensive error handling
 */
@RestController
@RequestMapping("/api/v1/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {
    
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private BlogUserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    private JwtProvider jwtProvider;
    
    @Autowired
    private RateLimitingService rateLimitingService;
    
    /**
     * User registration endpoint
     * 
     * @param signUpRequest Registration request
     * @param request HTTP request for IP-based rate limiting
     * @return Registration response
     */
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignUpForm signUpRequest, 
                                        HttpServletRequest request) {
        
        String clientIP = getClientIPAddress(request);
        
        // Check rate limiting
        if (!rateLimitingService.isRegistrationAllowed(clientIP)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("error", "Too many registration attempts. Please try again later."));
        }
        
        try {
            // Check if username exists
            if (userRepository.existsByUsername(signUpRequest.getUsername())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Username is already taken!"));
            }
            
            // Check if email exists
            if (userRepository.existsByEmail(signUpRequest.getEmail())) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Email is already in use!"));
            }
            
            // Create new user
            BlogUser user = new BlogUser(signUpRequest.getUsername(), 
                                       signUpRequest.getEmail(), 
                                       passwordEncoder.encode(signUpRequest.getPassword()));
            
            // Set additional user information
            user.setBio(signUpRequest.getBio());
            user.setOauthProvider("LOCAL");
            user.setEmailVerified(false);
            
            // Assign default role
            Role userRole = roleRepository.findByName(RoleName.USER)
                    .orElseThrow(() -> new RuntimeException("User role not found"));
            user.addRole(userRole);
            
            // Save user
            BlogUser savedUser = userRepository.save(user);
            
            logger.info("User registered successfully: {}", savedUser.getEmail());
            
            // Generate JWT tokens
            String accessToken = generateAccessToken(savedUser);
            String refreshToken = jwtProvider.generateRefreshToken(savedUser.getUsername());
            
            return ResponseEntity.ok(Map.of(
                "message", "User registered successfully",
                "accessToken", accessToken,
                "refreshToken", refreshToken,
                "tokenType", "Bearer",
                "expiresIn", 3600,
                "user", Map.of(
                    "id", savedUser.getId(),
                    "username", savedUser.getUsername(),
                    "email", savedUser.getEmail(),
                    "roles", savedUser.getRoles().stream()
                            .map(role -> role.getName().name())
                            .toArray()
                )
            ));
            
        } catch (Exception e) {
            logger.error("Registration error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Registration failed. Please try again."));
        }
    }
    
    /**
     * User login endpoint
     * 
     * @param loginRequest Login request
     * @param request HTTP request for rate limiting
     * @return Login response
     */
    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginForm loginRequest,
                                            HttpServletRequest request) {
        
        String clientIP = getClientIPAddress(request);
        
        // Check rate limiting
        if (!rateLimitingService.isLoginAllowed(clientIP, false)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("error", "Too many login attempts. Please try again later."));
        }
        
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsernameOrEmail(),
                            loginRequest.getPassword()
                    )
            );
            
            SecurityContextHolder.getContext().setAuthentication(authentication);
            
            // Get user details
            BlogUser user = (BlogUser) authentication.getPrincipal();
            user.updateLastActive();
            userRepository.save(user);
            
            // Generate JWT tokens
            String accessToken = generateAccessToken(user);
            String refreshToken = jwtProvider.generateRefreshToken(user.getUsername());
            
            logger.info("User logged in successfully: {}", user.getEmail());
            
            return ResponseEntity.ok(Map.of(
                "message", "Login successful",
                "accessToken", accessToken,
                "refreshToken", refreshToken,
                "tokenType", "Bearer",
                "expiresIn", 3600,
                "user", Map.of(
                    "id", user.getId(),
                    "username", user.getUsername(),
                    "email", user.getEmail(),
                    "roles", user.getRoles().stream()
                            .map(role -> role.getName().name())
                            .toArray(),
                    "isPremium", user.getIsPremium(),
                    "isVerified", user.getIsVerified()
                )
            ));
            
        } catch (Exception e) {
            logger.error("Login error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid username or password"));
        }
    }
    
    /**
     * Refresh JWT token endpoint
     * 
     * @param refreshTokenRequest Refresh token request
     * @return New access token
     */
    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> refreshTokenRequest) {
        try {
            String refreshToken = refreshTokenRequest.get("refreshToken");
            
            if (refreshToken == null || !jwtProvider.isRefreshToken(refreshToken)) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Invalid refresh token"));
            }
            
            // Validate refresh token
            if (!jwtProvider.validateJwtToken(refreshToken)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Refresh token is invalid or expired"));
            }
            
            // Get username from refresh token
            String username = jwtProvider.getUsernameFromJwtToken(refreshToken);
            
            // Get user details
            Optional<BlogUser> userOptional = userRepository.findByUsername(username);
            if (userOptional.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "User not found"));
            }
            
            BlogUser user = userOptional.get();
            
            // Generate new access token
            String newAccessToken = generateAccessToken(user);
            
            return ResponseEntity.ok(Map.of(
                "accessToken", newAccessToken,
                "tokenType", "Bearer",
                "expiresIn", 3600
            ));
            
        } catch (Exception e) {
            logger.error("Token refresh error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Token refresh failed"));
        }
    }
    
    /**
     * Get current user profile
     * 
     * @param authentication Current authentication
     * @return User profile
     */
    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        try {
            BlogUser user = (BlogUser) authentication.getPrincipal();
            
            Map<String, Object> userProfile = new HashMap<>();
            userProfile.put("id", user.getId());
            userProfile.put("username", user.getUsername());
            userProfile.put("email", user.getEmail());
            userProfile.put("bio", user.getBio() != null ? user.getBio() : "");
            userProfile.put("profileImageUrl", user.getProfileImageUrl() != null ? user.getProfileImageUrl() : "");
            userProfile.put("followersCount", user.getFollowersCount());
            userProfile.put("isPremium", user.getIsPremium());
            userProfile.put("isVerified", user.getIsVerified());
            userProfile.put("roles", user.getRoles().stream()
                    .map(role -> role.getName().name())
                    .toArray());
            userProfile.put("oauthProvider", user.getOauthProvider());
            userProfile.put("createdAt", user.getCreatedAt());
            userProfile.put("lastActive", user.getLastActive());
            return ResponseEntity.ok(userProfile);
            
        } catch (Exception e) {
            logger.error("Get current user error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to get user profile"));
        }
    }
    
    /**
     * Generate access token for user
     * 
     * @param user User object
     * @return JWT access token
     */
    private String generateAccessToken(BlogUser user) {
        Map<String, Object> additionalClaims = new HashMap<>();
        additionalClaims.put("userId", user.getId());
        additionalClaims.put("email", user.getEmail());
        additionalClaims.put("isPremium", user.getIsPremium());
        additionalClaims.put("isVerified", user.getIsVerified());
        additionalClaims.put("oauthProvider", user.getOauthProvider());
        
        return jwtProvider.generateJwtToken(user, additionalClaims);
    }
    
    /**
     * Get client IP address from request
     * 
     * @param request HTTP request
     * @return Client IP address
     */
    private String getClientIPAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIP = request.getHeader("X-Real-IP");
        if (xRealIP != null && !xRealIP.isEmpty()) {
            return xRealIP;
        }
        
        return request.getRemoteAddr();
    }
}
