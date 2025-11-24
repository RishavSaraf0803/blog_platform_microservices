package com.blogplatform.userservice.services;

import com.blogplatform.userservice.jwtfilter.JwtProvider;
import com.blogplatform.userservice.model.BlogUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;

/**
 * OAuth2 Authentication Success Handler
 * 
 * This handler is called when OAuth2 authentication is successful.
 * It generates JWT tokens and redirects the user to the frontend with tokens.
 * 
 * Key Features:
 * - JWT token generation after OAuth2 success
 * - Redirect to frontend with tokens
 * - User information handling
 * - Error handling for token generation
 */
@Component
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(OAuth2AuthenticationSuccessHandler.class);
    
    @Autowired
    private JwtProvider jwtProvider;
    
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                      Authentication authentication) throws IOException, ServletException {
        
        try {
            OAuth2UserPrincipal oauth2User = (OAuth2UserPrincipal) authentication.getPrincipal();
            BlogUser user = oauth2User.getUser();
            
            logger.info("OAuth2 authentication successful for user: {}", user.getEmail());
            
            // Generate JWT tokens
            String accessToken = generateAccessToken(user);
            String refreshToken = jwtProvider.generateRefreshToken(user.getUsername());
            
            // Build redirect URL with tokens
            String targetUrl = determineTargetUrl(request, response, authentication);
            String redirectUrl = UriComponentsBuilder.fromUriString(targetUrl)
                    .queryParam("access_token", accessToken)
                    .queryParam("refresh_token", refreshToken)
                    .queryParam("token_type", "Bearer")
                    .queryParam("expires_in", 3600) // 1 hour
                    .build()
                    .toUriString();
            
            logger.info("Redirecting to: {}", redirectUrl);
            getRedirectStrategy().sendRedirect(request, response, redirectUrl);
            
        } catch (Exception e) {
            logger.error("Error in OAuth2 success handler: {}", e.getMessage());
            super.onAuthenticationSuccess(request, response, authentication);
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
     * Determine target URL for redirect
     * 
     * @param request HTTP request
     * @param response HTTP response
     * @param authentication Authentication object
     * @return Target URL
     */
    protected String determineTargetUrl(HttpServletRequest request, HttpServletResponse response,
                                      Authentication authentication) {
        
        // Check for saved request
        String targetUrl = getSavedRequest(request, response);
        if (targetUrl != null) {
            return targetUrl;
        }
        
        // Default redirect URL
        return "http://localhost:3000/auth/callback";
    }
    
    /**
     * Get saved request URL
     * 
     * @param request HTTP request
     * @param response HTTP response
     * @return Saved request URL or null
     */
    private String getSavedRequest(HttpServletRequest request, HttpServletResponse response) {
        try {
            // This would typically use SavedRequestAwareAuthenticationSuccessHandler
            // For now, return null to use default behavior
            return null;
        } catch (Exception e) {
            logger.error("Error getting saved request: {}", e.getMessage());
            return null;
        }
    }
}
