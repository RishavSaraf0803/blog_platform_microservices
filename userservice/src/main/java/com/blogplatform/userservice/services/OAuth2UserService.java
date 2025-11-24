package com.blogplatform.userservice.services;

import com.blogplatform.userservice.model.BlogUser;
import com.blogplatform.userservice.model.Role;
import com.blogplatform.userservice.model.RoleName;
import com.blogplatform.userservice.repositroy.BlogUserRepository;
import com.blogplatform.userservice.repositroy.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

/**
 * OAuth 2.0 User Service for External Provider Authentication
 * 
 * This service handles OAuth 2.0 authentication with external providers like Google and GitHub.
 * It processes OAuth 2.0 user information and creates or updates local user accounts.
 * 
 * Supported Providers:
 * - Google OAuth 2.0
 * - GitHub OAuth 2.0
 * 
 * Key Features:
 * - Automatic user registration for new OAuth users
 * - Account linking for existing users
 * - Role assignment based on provider
 * - Profile information synchronization
 * - Email verification handling
 */
@Service
@Transactional
public class OAuth2UserService extends DefaultOAuth2UserService {
    
    private static final Logger logger = LoggerFactory.getLogger(OAuth2UserService.class);
    
    @Autowired
    private BlogUserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;
    
    /**
     * Load user information from OAuth 2.0 provider
     * 
     * @param userRequest OAuth 2.0 user request
     * @return OAuth 2.0 user with local account information
     * @throws OAuth2AuthenticationException if user loading fails
     */
    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oauth2User = super.loadUser(userRequest);
        
        try {
            return processOAuth2User(userRequest, oauth2User);
        } catch (Exception ex) {
            logger.error("Error processing OAuth2 user: {}", ex.getMessage());
            throw new OAuth2AuthenticationException(new OAuth2Error("processing_error", "Error processing OAuth2 user", null));
        }
    }
    
    /**
     * Process OAuth 2.0 user information and create/update local account
     * 
     * @param userRequest OAuth 2.0 user request
     * @param oauth2User OAuth 2.0 user information
     * @return Processed OAuth 2.0 user
     */
    private OAuth2User processOAuth2User(OAuth2UserRequest userRequest, OAuth2User oauth2User) {
        String provider = userRequest.getClientRegistration().getRegistrationId();
        Map<String, Object> attributes = oauth2User.getAttributes();
        
        logger.info("Processing OAuth2 user from provider: {}", provider);
        
        String email = getEmailFromAttributes(provider, attributes);
        String name = getNameFromAttributes(provider, attributes);
        String providerId = getProviderIdFromAttributes(provider, attributes);
        
        if (email == null || email.isEmpty()) {
            throw new OAuth2AuthenticationException(new OAuth2Error("email_not_found", "Email not found from OAuth2 provider", null));
        }
        
        Optional<BlogUser> userOptional = userRepository.findByEmail(email);
        BlogUser user;
        
        if (userOptional.isPresent()) {
            // Update existing user
            user = userOptional.get();
            user = updateExistingUser(user, provider, providerId, attributes);
            logger.info("Updated existing user: {}", email);
        } else {
            // Create new user
            user = registerNewUser(provider, email, name, providerId, attributes);
            logger.info("Created new user: {}", email);
        }
        
        return new OAuth2UserPrincipal(user, attributes);
    }
    
    /**
     * Register new user from OAuth 2.0 provider
     * 
     * @param provider OAuth provider name
     * @param email User email
     * @param name User name
     * @param providerId Provider-specific user ID
     * @param attributes OAuth attributes
     * @return Created user
     */
    private BlogUser registerNewUser(String provider, String email, String name, String providerId, Map<String, Object> attributes) {
        BlogUser user = new BlogUser();
        user.setEmail(email);
        user.setUsername(generateUsername(email, name));
        user.setOauthProvider(provider.toUpperCase());
        user.setOauthProviderId(providerId);
        user.setEmailVerified(true);
        user.setIsActive(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        user.setLastActive(LocalDateTime.now());
        
        // Set profile information from OAuth attributes
        setProfileInformation(user, provider, attributes);
        
        // Assign default role
        assignDefaultRole(user);
        
        return userRepository.save(user);
    }
    
    /**
     * Update existing user with OAuth 2.0 information
     * 
     * @param existingUser Existing user
     * @param provider OAuth provider name
     * @param providerId Provider-specific user ID
     * @param attributes OAuth attributes
     * @return Updated user
     */
    private BlogUser updateExistingUser(BlogUser existingUser, String provider, String providerId, Map<String, Object> attributes) {
        existingUser.setOauthProvider(provider.toUpperCase());
        existingUser.setOauthProviderId(providerId);
        existingUser.setLastActive(LocalDateTime.now());
        existingUser.setUpdatedAt(LocalDateTime.now());
        
        // Update profile information if not already set
        if (existingUser.getProfileImageUrl() == null) {
            setProfileInformation(existingUser, provider, attributes);
        }
        
        return userRepository.save(existingUser);
    }
    
    /**
     * Set profile information from OAuth attributes
     * 
     * @param user User to update
     * @param provider OAuth provider name
     * @param attributes OAuth attributes
     */
    private void setProfileInformation(BlogUser user, String provider, Map<String, Object> attributes) {
        switch (provider.toLowerCase()) {
            case "google":
                user.setProfileImageUrl((String) attributes.get("picture"));
                break;
            case "github":
                user.setProfileImageUrl((String) attributes.get("avatar_url"));
                break;
            default:
                // Handle other providers
                break;
        }
    }
    
    /**
     * Assign default role to new user
     * 
     * @param user User to assign role
     */
    private void assignDefaultRole(BlogUser user) {
        Role userRole = roleRepository.findByName(RoleName.USER)
                .orElseThrow(() -> new RuntimeException("User role not found"));
        user.addRole(userRole);
    }
    
    /**
     * Generate username from email and name
     * 
     * @param email User email
     * @param name User name
     * @return Generated username
     */
    private String generateUsername(String email, String name) {
        String baseUsername = name != null ? name.replaceAll("\\s+", "").toLowerCase() : 
                             email.substring(0, email.indexOf("@"));
        
        String username = baseUsername;
        int counter = 1;
        
        while (userRepository.existsByUsername(username)) {
            username = baseUsername + counter;
            counter++;
        }
        
        return username;
    }
    
    /**
     * Extract email from OAuth attributes based on provider
     * 
     * @param provider OAuth provider name
     * @param attributes OAuth attributes
     * @return User email
     */
    private String getEmailFromAttributes(String provider, Map<String, Object> attributes) {
        switch (provider.toLowerCase()) {
            case "google":
                return (String) attributes.get("email");
            case "github":
                return (String) attributes.get("email");
            default:
                return (String) attributes.get("email");
        }
    }
    
    /**
     * Extract name from OAuth attributes based on provider
     * 
     * @param provider OAuth provider name
     * @param attributes OAuth attributes
     * @return User name
     */
    private String getNameFromAttributes(String provider, Map<String, Object> attributes) {
        switch (provider.toLowerCase()) {
            case "google":
                return (String) attributes.get("name");
            case "github":
                return (String) attributes.get("name");
            default:
                return (String) attributes.get("name");
        }
    }
    
    /**
     * Extract provider ID from OAuth attributes based on provider
     * 
     * @param provider OAuth provider name
     * @param attributes OAuth attributes
     * @return Provider-specific user ID
     */
    private String getProviderIdFromAttributes(String provider, Map<String, Object> attributes) {
        switch (provider.toLowerCase()) {
            case "google":
                return (String) attributes.get("sub");
            case "github":
                return attributes.get("id").toString();
            default:
                return attributes.get("id").toString();
        }
    }
}
