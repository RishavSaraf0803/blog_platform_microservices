package com.blogplatform.paymentservice.service;

import com.blogplatform.paymentservice.dto.CancelSubscriptionRequest;
import com.blogplatform.paymentservice.dto.SubscribeRequest;
import com.blogplatform.paymentservice.model.SubscriptionPlan;
import com.blogplatform.paymentservice.model.Transaction;
import com.blogplatform.paymentservice.model.UserSubscription;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Payment Service Interface - Business logic for subscriptions and transactions
 */
public interface PaymentService {

    // Subscription Plans
    List<SubscriptionPlan> getAllActivePlans();

    SubscriptionPlan getPlanByType(SubscriptionPlan.PlanType planType);

    void initializeDefaultPlans();

    // User Subscriptions
    UserSubscription subscribe(SubscribeRequest request);

    UserSubscription getUserActiveSubscription(String userId);

    UserSubscription cancelSubscription(CancelSubscriptionRequest request);

    List<UserSubscription> getUserSubscriptionHistory(String userId);

    // Transactions
    Transaction createTransaction(Transaction transaction);

    Transaction updateTransactionStatus(String transactionId, Transaction.TransactionStatus status, String failureReason);

    Page<Transaction> getUserTransactions(String userId, Pageable pageable);

    Transaction getTransactionById(String transactionId);

    // Background jobs
    void processSubscriptionRenewals();

    void expireOldSubscriptions();
}
