package com.blogplatform.paymentservice.controller;

import com.blogplatform.paymentservice.dto.ApiResponse;
import com.blogplatform.paymentservice.dto.CancelSubscriptionRequest;
import com.blogplatform.paymentservice.dto.SubscribeRequest;
import com.blogplatform.paymentservice.model.SubscriptionPlan;
import com.blogplatform.paymentservice.model.Transaction;
import com.blogplatform.paymentservice.model.UserSubscription;
import com.blogplatform.paymentservice.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * Payment Controller - RESTful API for subscription and payment management
 */
@RestController
@RequestMapping("/api/v1/payment")
@CrossOrigin(origins = "*")
public class PaymentController {

    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);

    @Autowired
    private PaymentService paymentService;

    /**
     * Get all active subscription plans
     */
    @GetMapping("/plans")
    public ResponseEntity<ApiResponse<List<SubscriptionPlan>>> getAllPlans() {
        logger.info("Fetching all active subscription plans");
        List<SubscriptionPlan> plans = paymentService.getAllActivePlans();
        return ResponseEntity.ok(ApiResponse.success("Plans retrieved successfully", plans));
    }

    /**
     * Get specific subscription plan
     */
    @GetMapping("/plans/{planType}")
    public ResponseEntity<ApiResponse<SubscriptionPlan>> getPlanByType(
            @PathVariable SubscriptionPlan.PlanType planType) {
        logger.info("Fetching plan: {}", planType);
        SubscriptionPlan plan = paymentService.getPlanByType(planType);
        return ResponseEntity.ok(ApiResponse.success("Plan retrieved successfully", plan));
    }

    /**
     * Subscribe user to a plan
     */
    @PostMapping("/subscribe")
    public ResponseEntity<ApiResponse<UserSubscription>> subscribe(
            @Valid @RequestBody SubscribeRequest request) {
        logger.info("Processing subscription request for user: {}", request.getUserId());
        try {
            UserSubscription subscription = paymentService.subscribe(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success("Subscription created successfully", subscription));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(ApiResponse.error(e.getMessage()));
        } catch (Exception e) {
            logger.error("Error processing subscription", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to process subscription: " + e.getMessage()));
        }
    }

    /**
     * Get user's active subscription
     */
    @GetMapping("/subscription")
    public ResponseEntity<ApiResponse<UserSubscription>> getUserSubscription(
            @RequestParam String userId) {
        logger.info("Fetching active subscription for user: {}", userId);
        UserSubscription subscription = paymentService.getUserActiveSubscription(userId);

        if (subscription == null) {
            return ResponseEntity.ok(ApiResponse.success("No active subscription found", null));
        }

        return ResponseEntity.ok(ApiResponse.success("Subscription retrieved successfully", subscription));
    }

    /**
     * Get user's subscription history
     */
    @GetMapping("/subscriptions/history")
    public ResponseEntity<ApiResponse<List<UserSubscription>>> getSubscriptionHistory(
            @RequestParam String userId) {
        logger.info("Fetching subscription history for user: {}", userId);
        List<UserSubscription> history = paymentService.getUserSubscriptionHistory(userId);
        return ResponseEntity.ok(ApiResponse.success("Subscription history retrieved", history));
    }

    /**
     * Cancel subscription
     */
    @PostMapping("/subscription/cancel")
    public ResponseEntity<ApiResponse<UserSubscription>> cancelSubscription(
            @Valid @RequestBody CancelSubscriptionRequest request) {
        logger.info("Processing cancellation request for user: {}", request.getUserId());
        try {
            UserSubscription subscription = paymentService.cancelSubscription(request);
            return ResponseEntity.ok(ApiResponse.success("Subscription cancelled successfully", subscription));
        } catch (Exception e) {
            logger.error("Error cancelling subscription", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error("Failed to cancel subscription: " + e.getMessage()));
        }
    }

    /**
     * Get user's transaction history
     */
    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<Page<Transaction>>> getTransactions(
            @RequestParam String userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        logger.info("Fetching transactions for user: {} (page: {}, size: {})", userId, page, size);
        Page<Transaction> transactions = paymentService.getUserTransactions(
                userId, PageRequest.of(page, size));
        return ResponseEntity.ok(ApiResponse.success("Transactions retrieved successfully", transactions));
    }

    /**
     * Get specific transaction
     */
    @GetMapping("/transactions/{transactionId}")
    public ResponseEntity<ApiResponse<Transaction>> getTransaction(
            @PathVariable String transactionId) {
        logger.info("Fetching transaction: {}", transactionId);
        try {
            Transaction transaction = paymentService.getTransactionById(transactionId);
            return ResponseEntity.ok(ApiResponse.success("Transaction retrieved successfully", transaction));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(ApiResponse.error("Transaction not found"));
        }
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(ApiResponse.success("Payment service is healthy", "OK"));
    }

    /**
     * Initialize default plans (admin endpoint)
     */
    @PostMapping("/admin/init-plans")
    public ResponseEntity<ApiResponse<String>> initializePlans() {
        logger.info("Initializing default subscription plans");
        paymentService.initializeDefaultPlans();
        return ResponseEntity.ok(ApiResponse.success("Plans initialized successfully", "OK"));
    }

    /**
     * Exception handlers
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<String>> handleIllegalArgument(IllegalArgumentException e) {
        return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<String>> handleGenericException(Exception e) {
        logger.error("Unexpected error", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("An unexpected error occurred"));
    }
}
