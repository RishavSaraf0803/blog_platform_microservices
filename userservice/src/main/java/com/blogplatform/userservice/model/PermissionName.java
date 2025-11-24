package com.blogplatform.userservice.model;

/**
 * Permission Name Enumeration
 * 
 * Defines all available permissions in the system.
 * Permissions are organized by resource and action:
 * 
 * Resource Categories:
 * - BLOG: Blog-related permissions
 * - USER: User management permissions
 * - SYSTEM: System administration permissions
 * - PAYMENT: Payment-related permissions
 * - COMMENT: Comment-related permissions
 * - SUBSCRIPTION: Subscription-related permissions
 * 
 * Action Types:
 * - READ: View/read access
 * - WRITE: Create/update access
 * - DELETE: Delete access
 * - ADMIN: Administrative access
 */
public enum PermissionName {
    
    // Blog Permissions
    BLOG_READ("Read blog posts"),
    BLOG_WRITE("Create and edit blog posts"),
    BLOG_DELETE("Delete blog posts"),
    BLOG_PUBLISH("Publish blog posts"),
    BLOG_MODERATE("Moderate blog content"),
    
    // User Permissions
    USER_READ("View user profiles"),
    USER_WRITE("Create and edit user profiles"),
    USER_DELETE("Delete user accounts"),
    USER_MODERATE("Moderate user accounts"),
    USER_ADMIN("Administer user accounts"),
    
    // System Permissions
    SYSTEM_READ("View system information"),
    SYSTEM_WRITE("Modify system configuration"),
    SYSTEM_ADMIN("Administer system"),
    SYSTEM_MONITOR("Monitor system health"),
    
    // Payment Permissions
    PAYMENT_READ("View payment information"),
    PAYMENT_WRITE("Process payments"),
    PAYMENT_ADMIN("Administer payments"),
    
    // Comment Permissions
    COMMENT_READ("Read comments"),
    COMMENT_WRITE("Create and edit comments"),
    COMMENT_DELETE("Delete comments"),
    COMMENT_MODERATE("Moderate comments"),
    
    // Subscription Permissions
    SUBSCRIPTION_READ("View subscriptions"),
    SUBSCRIPTION_WRITE("Manage subscriptions"),
    SUBSCRIPTION_ADMIN("Administer subscriptions"),
    
    // Analytics Permissions
    ANALYTICS_READ("View analytics data"),
    ANALYTICS_WRITE("Generate analytics reports"),
    ANALYTICS_ADMIN("Administer analytics");
    
    private final String description;
    
    PermissionName(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    /**
     * Get the resource category for this permission
     * 
     * @return The resource category (e.g., "BLOG", "USER")
     */
    public String getResource() {
        String name = this.name();
        int underscoreIndex = name.indexOf('_');
        return underscoreIndex > 0 ? name.substring(0, underscoreIndex) : name;
    }
    
    /**
     * Get the action for this permission
     * 
     * @return The action (e.g., "READ", "WRITE", "DELETE")
     */
    public String getAction() {
        String name = this.name();
        int underscoreIndex = name.indexOf('_');
        return underscoreIndex > 0 ? name.substring(underscoreIndex + 1) : name;
    }
    
    /**
     * Check if this permission is related to a specific resource
     * 
     * @param resource The resource to check
     * @return true if this permission is related to the resource
     */
    public boolean isResource(String resource) {
        return getResource().equalsIgnoreCase(resource);
    }
    
    /**
     * Check if this permission involves a specific action
     * 
     * @param action The action to check
     * @return true if this permission involves the action
     */
    public boolean isAction(String action) {
        return getAction().equalsIgnoreCase(action);
    }
}
