package com.blogplatform.paymentservice.dto;

import javax.validation.constraints.NotBlank;

public class CancelSubscriptionRequest {

    @NotBlank(message = "User ID is required")
    private String userId;

    private String reason;

    private Boolean cancelImmediately;

    // Constructors
    public CancelSubscriptionRequest() {
        this.cancelImmediately = false;
    }

    public CancelSubscriptionRequest(String userId, String reason) {
        this.userId = userId;
        this.reason = reason;
        this.cancelImmediately = false;
    }

    // Getters and Setters
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Boolean getCancelImmediately() {
        return cancelImmediately;
    }

    public void setCancelImmediately(Boolean cancelImmediately) {
        this.cancelImmediately = cancelImmediately;
    }
}
