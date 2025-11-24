package com.blogplatform.userservice.services;

import com.blogplatform.userservice.model.BlogUser;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * OAuth2UserPrincipal - Custom OAuth2User implementation
 * 
 * This class implements OAuth2User interface to provide user information
 * from OAuth2 authentication providers (Google, GitHub, etc.).
 * 
 * Key Features:
 * - Integrates OAuth2 user data with local user account
 * - Provides Spring Security authorities
 * - Maintains OAuth2 attributes for additional information
 * - Supports multiple OAuth2 providers
 */
public class OAuth2UserPrincipal implements OAuth2User {
    
    private final BlogUser user;
    private final Map<String, Object> attributes;
    
    /**
     * Constructor
     * 
     * @param user Local user account
     * @param attributes OAuth2 attributes from provider
     */
    public OAuth2UserPrincipal(BlogUser user, Map<String, Object> attributes) {
        this.user = user;
        this.attributes = attributes;
    }
    
    /**
     * Get user authorities (roles and permissions)
     * 
     * @return Collection of granted authorities
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return user.getAuthorities();
    }
    
    /**
     * Get OAuth2 attributes from provider
     * 
     * @return Map of OAuth2 attributes
     */
    @Override
    public Map<String, Object> getAttributes() {
        return attributes;
    }
    
    /**
     * Get user name (username from local account)
     * 
     * @return Username
     */
    @Override
    public String getName() {
        return user.getUsername();
    }
    
    /**
     * Get local user account
     * 
     * @return BlogUser object
     */
    public BlogUser getUser() {
        return user;
    }
    
    /**
     * Get user ID
     * 
     * @return User ID
     */
    public Long getId() {
        return user.getId();
    }
    
    /**
     * Get user email
     * 
     * @return User email
     */
    public String getEmail() {
        return user.getEmail();
    }
    
    /**
     * Check if user has specific role
     * 
     * @param roleName Role name to check
     * @return true if user has the role
     */
    public boolean hasRole(String roleName) {
        return user.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + roleName));
    }
    
    /**
     * Check if user is admin
     * 
     * @return true if user is admin
     */
    public boolean isAdmin() {
        return hasRole("ADMIN");
    }
    
    /**
     * Check if user is moderator
     * 
     * @return true if user is moderator
     */
    public boolean isModerator() {
        return hasRole("MODERATOR");
    }
    
    /**
     * Check if user is author
     * 
     * @return true if user is author
     */
    public boolean isAuthor() {
        return hasRole("AUTHOR");
    }
    
    /**
     * Get OAuth2 provider
     * 
     * @return OAuth2 provider name
     */
    public String getOAuth2Provider() {
        return user.getOauthProvider();
    }
    
    /**
     * Check if user is verified
     * 
     * @return true if user is verified
     */
    public boolean isVerified() {
        return user.getIsVerified();
    }
    
    /**
     * Check if user is premium
     * 
     * @return true if user is premium
     */
    public boolean isPremium() {
        return user.getIsPremium();
    }
}
