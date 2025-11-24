package com.blogplatform.userservice.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * OAuth2 Authentication Failure Handler
 * 
 * This handler is called when OAuth2 authentication fails.
 * It redirects the user to the frontend with error information.
 * 
 * Key Features:
 * - Error handling for OAuth2 failures
 * - Redirect to frontend with error details
 * - Logging of authentication failures
 * - User-friendly error messages
 */
@Component
public class OAuth2AuthenticationFailureHandler extends SimpleUrlAuthenticationFailureHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(OAuth2AuthenticationFailureHandler.class);
    
    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
                                     AuthenticationException exception) throws IOException, ServletException {
        
        logger.error("OAuth2 authentication failed: {}", exception.getMessage());
        
        // Build error URL
        String targetUrl = UriComponentsBuilder.fromUriString("http://localhost:3000/auth/error")
                .queryParam("error", "authentication_failed")
                .queryParam("message", getErrorMessage(exception))
                .build()
                .toUriString();
        
        logger.info("Redirecting to error page: {}", targetUrl);
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
    
    /**
     * Get user-friendly error message
     * 
     * @param exception Authentication exception
     * @return Error message
     */
    private String getErrorMessage(AuthenticationException exception) {
        String errorMessage = exception.getMessage();
        
        if (errorMessage.contains("access_denied")) {
            return "Access was denied. Please try again.";
        } else if (errorMessage.contains("invalid_request")) {
            return "Invalid authentication request. Please try again.";
        } else if (errorMessage.contains("server_error")) {
            return "Authentication server error. Please try again later.";
        } else {
            return "Authentication failed. Please try again.";
        }
    }
}
