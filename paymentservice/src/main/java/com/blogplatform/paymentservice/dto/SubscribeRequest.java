package com.blogplatform.paymentservice.dto;

import com.blogplatform.paymentservice.model.SubscriptionPlan.PlanType;
import com.blogplatform.paymentservice.model.UserSubscription.BillingCycle;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

public class SubscribeRequest {

    @NotBlank(message = "User ID is required")
    private String userId;

    @NotNull(message = "Plan type is required")
    private PlanType planType;

    @NotNull(message = "Billing cycle is required")
    private BillingCycle billingCycle;

    private String paymentMethodToken;

    // Constructors
    public SubscribeRequest() {}

    public SubscribeRequest(String userId, PlanType planType, BillingCycle billingCycle) {
        this.userId = userId;
        this.planType = planType;
        this.billingCycle = billingCycle;
    }

    // Getters and Setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public PlanType getPlanType() {
        return planType;
    }

    public void setPlanType(PlanType planType) {
        this.planType = planType;
    }

    public BillingCycle getBillingCycle() {
        return billingCycle;
    }

    public void setBillingCycle(BillingCycle billingCycle) {
        this.billingCycle = billingCycle;
    }

    public String getPaymentMethodToken() {
        return paymentMethodToken;
    }

    public void setPaymentMethodToken(String paymentMethodToken) {
        this.paymentMethodToken = paymentMethodToken;
    }
}
