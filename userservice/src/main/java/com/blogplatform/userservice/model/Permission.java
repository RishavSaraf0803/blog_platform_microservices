package com.blogplatform.userservice.model;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * Permission Model for Granular Access Control
 * 
 * This model defines specific permissions that can be assigned to roles.
 * Permissions represent the smallest unit of access control in the system.
 * 
 * Key Features:
 * - Granular permission system
 * - Resource-based permissions (BLOG_READ, BLOG_WRITE, etc.)
 * - Action-based permissions (CREATE, READ, UPDATE, DELETE)
 * - Many-to-many relationship with roles
 * 
 * Permission Categories:
 * - BLOG_*: Blog-related permissions
 * - USER_*: User management permissions
 * - SYSTEM_*: System administration permissions
 * - PAYMENT_*: Payment-related permissions
 */
@Entity
@Table(name = "permissions")
public class Permission {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 50, unique = true)
    private PermissionName name;
    
    @NotBlank
    @Size(max = 200)
    private String description;
    
    @Size(max = 50)
    private String resource; // BLOG, USER, SYSTEM, PAYMENT
    
    @Size(max = 50)
    private String action; // READ, WRITE, DELETE, ADMIN
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // Constructors
    public Permission() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    public Permission(PermissionName name, String description, String resource, String action) {
        this();
        this.name = name;
        this.description = description;
        this.resource = resource;
        this.action = action;
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public PermissionName getName() {
        return name;
    }
    
    public void setName(PermissionName name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getResource() {
        return resource;
    }
    
    public void setResource(String resource) {
        this.resource = resource;
    }
    
    public String getAction() {
        return action;
    }
    
    public void setAction(String action) {
        this.action = action;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    @Override
    public String toString() {
        return "Permission{" +
                "id=" + id +
                ", name=" + name +
                ", description='" + description + '\'' +
                ", resource='" + resource + '\'' +
                ", action='" + action + '\'' +
                ", isActive=" + isActive +
                '}';
    }
}
