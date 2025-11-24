package com.blogplatform.paymentservice.model;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Subscription Plan entity representing different pricing tiers
 */
@Entity
@Table(name = "subscription_plans")
public class SubscriptionPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 50)
    @Enumerated(EnumType.STRING)
    private PlanType planType;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monthlyPrice;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal yearlyPrice;

    @Column(nullable = false)
    private Integer maxPosts;

    @Column(nullable = false)
    private Boolean premiumContentAccess;

    @Column(nullable = false)
    private Boolean analyticsAccess;

    @Column(nullable = false)
    private Boolean prioritySupport;

    @Column(nullable = false)
    private Boolean customDomain;

    @Column(nullable = false)
    private Boolean isActive;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum PlanType {
        FREE, BASIC, PREMIUM, PRO
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isActive == null) {
            isActive = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Constructors
    public SubscriptionPlan() {}

    public SubscriptionPlan(PlanType planType, String name, String description,
                           BigDecimal monthlyPrice, BigDecimal yearlyPrice,
                           Integer maxPosts, Boolean premiumContentAccess,
                           Boolean analyticsAccess, Boolean prioritySupport,
                           Boolean customDomain) {
        this.planType = planType;
        this.name = name;
        this.description = description;
        this.monthlyPrice = monthlyPrice;
        this.yearlyPrice = yearlyPrice;
        this.maxPosts = maxPosts;
        this.premiumContentAccess = premiumContentAccess;
        this.analyticsAccess = analyticsAccess;
        this.prioritySupport = prioritySupport;
        this.customDomain = customDomain;
        this.isActive = true;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PlanType getPlanType() {
        return planType;
    }

    public void setPlanType(PlanType planType) {
        this.planType = planType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getMonthlyPrice() {
        return monthlyPrice;
    }

    public void setMonthlyPrice(BigDecimal monthlyPrice) {
        this.monthlyPrice = monthlyPrice;
    }

    public BigDecimal getYearlyPrice() {
        return yearlyPrice;
    }

    public void setYearlyPrice(BigDecimal yearlyPrice) {
        this.yearlyPrice = yearlyPrice;
    }

    public Integer getMaxPosts() {
        return maxPosts;
    }

    public void setMaxPosts(Integer maxPosts) {
        this.maxPosts = maxPosts;
    }

    public Boolean getPremiumContentAccess() {
        return premiumContentAccess;
    }

    public void setPremiumContentAccess(Boolean premiumContentAccess) {
        this.premiumContentAccess = premiumContentAccess;
    }

    public Boolean getAnalyticsAccess() {
        return analyticsAccess;
    }

    public void setAnalyticsAccess(Boolean analyticsAccess) {
        this.analyticsAccess = analyticsAccess;
    }

    public Boolean getPrioritySupport() {
        return prioritySupport;
    }

    public void setPrioritySupport(Boolean prioritySupport) {
        this.prioritySupport = prioritySupport;
    }

    public Boolean getCustomDomain() {
        return customDomain;
    }

    public void setCustomDomain(Boolean customDomain) {
        this.customDomain = customDomain;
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
}
