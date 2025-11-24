package com.blogplatform.userservice.model;

/**
 * Role Name Enumeration
 * 
 * Defines the available roles in the system with their hierarchy:
 * 
 * Role Hierarchy (from highest to lowest authority):
 * 1. ADMIN - Full system access
 * 2. MODERATOR - Content moderation and user management
 * 3. AUTHOR - Content creation and management
 * 4. USER - Basic user operations
 * 
 * Each role inherits permissions from lower roles in the hierarchy.
 */
public enum RoleName {
    /**
     * Administrator Role
     * - Full system access
     * - User management
     * - System configuration
     * - All permissions
     */
    ADMIN("Administrator"),
    
    /**
     * Moderator Role
     * - Content moderation
     * - User management (limited)
     * - Comment management
     * - Report handling
     */
    MODERATOR("Moderator"),
    
    /**
     * Author Role
     * - Content creation
     * - Blog management
     * - Comment management
     * - Profile management
     */
    AUTHOR("Author"),
    
    /**
     * Regular User Role
     * - Basic user operations
     * - Comment creation
     * - Profile management
     * - Following other users
     */
    USER("User");
    
    private final String displayName;
    
    RoleName(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Check if this role has higher or equal authority than the given role
     * 
     * @param otherRole The role to compare against
     * @return true if this role has higher or equal authority
     */
    public boolean hasAuthorityOver(RoleName otherRole) {
        return this.ordinal() <= otherRole.ordinal();
    }
    
    /**
     * Get the role hierarchy level (0 = highest authority)
     * 
     * @return The hierarchy level
     */
    public int getHierarchyLevel() {
        return this.ordinal();
    }
}