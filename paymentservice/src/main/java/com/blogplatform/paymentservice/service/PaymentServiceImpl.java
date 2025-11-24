package com.blogplatform.paymentservice.service;

import com.blogplatform.paymentservice.dto.CancelSubscriptionRequest;
import com.blogplatform.paymentservice.dto.SubscribeRequest;
import com.blogplatform.paymentservice.exceptions.MethodNotFoundException;
import com.blogplatform.paymentservice.model.SubscriptionPlan;
import com.blogplatform.paymentservice.model.Transaction;
import com.blogplatform.paymentservice.model.UserSubscription;
import com.blogplatform.paymentservice.repository.SubscriptionPlanRepository;
import com.blogplatform.paymentservice.repository.TransactionRepository;
import com.blogplatform.paymentservice.repository.UserSubscriptionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private static final Logger logger = LoggerFactory.getLogger(PaymentServiceImpl.class);

    @Autowired
    private SubscriptionPlanRepository planRepository;

    @Autowired
    private UserSubscriptionRepository subscriptionRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @PostConstruct
    public void init() {
        initializeDefaultPlans();
    }

    @Override
    public List<SubscriptionPlan> getAllActivePlans() {
        return planRepository.findByIsActiveTrue();
    }

    @Override
    public SubscriptionPlan getPlanByType(SubscriptionPlan.PlanType planType) {
        return planRepository.findByPlanType(planType)
                .orElseThrow(() -> new MethodNotFoundException("Plan not found: " + planType));
    }

    @Override
    public void initializeDefaultPlans() {
        // Check if plans already exist
        if (planRepository.count() > 0) {
            logger.info("Subscription plans already initialized");
            return;
        }

        logger.info("Initializing default subscription plans");

        // FREE plan
        SubscriptionPlan freePlan = new SubscriptionPlan(
                SubscriptionPlan.PlanType.FREE,
                "Free",
                "Perfect for getting started with blogging",
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                10,
                false,
                false,
                false,
                false
        );

        // BASIC plan
        SubscriptionPlan basicPlan = new SubscriptionPlan(
                SubscriptionPlan.PlanType.BASIC,
                "Basic",
                "For regular bloggers who want more features",
                new BigDecimal("9.99"),
                new BigDecimal("99.00"),
                50,
                true,
                false,
                false,
                false
        );

        // PREMIUM plan
        SubscriptionPlan premiumPlan = new SubscriptionPlan(
                SubscriptionPlan.PlanType.PREMIUM,
                "Premium",
                "For serious content creators",
                new BigDecimal("19.99"),
                new BigDecimal("199.00"),
                -1, // unlimited
                true,
                true,
                true,
                false
        );

        // PRO plan
        SubscriptionPlan proPlan = new SubscriptionPlan(
                SubscriptionPlan.PlanType.PRO,
                "Pro",
                "Everything you need for professional blogging",
                new BigDecimal("49.99"),
                new BigDecimal("499.00"),
                -1, // unlimited
                true,
                true,
                true,
                true
        );

        planRepository.save(freePlan);
        planRepository.save(basicPlan);
        planRepository.save(premiumPlan);
        planRepository.save(proPlan);

        logger.info("Default subscription plans initialized successfully");
    }

    @Override
    public UserSubscription subscribe(SubscribeRequest request) {
        // Check if user already has an active subscription
        subscriptionRepository.findActiveSubscriptionByUserId(request.getUserId())
                .ifPresent(sub -> {
                    throw new IllegalStateException("User already has an active subscription");
                });

        // Get the plan
        SubscriptionPlan plan = getPlanByType(request.getPlanType());

        // Create subscription
        UserSubscription subscription = new UserSubscription(
                request.getUserId(),
                plan,
                UserSubscription.SubscriptionStatus.ACTIVE,
                request.getBillingCycle()
        );

        // For free plan, no payment required
        if (plan.getPlanType() == SubscriptionPlan.PlanType.FREE) {
            subscription = subscriptionRepository.save(subscription);
            logger.info("User {} subscribed to FREE plan", request.getUserId());
            return subscription;
        }

        // For paid plans, create a transaction
        BigDecimal amount = request.getBillingCycle() == UserSubscription.BillingCycle.MONTHLY
                ? plan.getMonthlyPrice()
                : plan.getYearlyPrice();

        Transaction transaction = new Transaction(
                UUID.randomUUID().toString(),
                request.getUserId(),
                amount,
                Transaction.TransactionType.SUBSCRIPTION,
                "Subscription to " + plan.getName() + " plan"
        );
        transaction.setPaymentMethod(Transaction.PaymentMethod.CREDIT_CARD);
        transaction.setStatus(Transaction.TransactionStatus.SUCCESS); // Simulated success
        transaction.setProcessedAt(LocalDateTime.now());

        // Save subscription first to get the ID
        subscription = subscriptionRepository.save(subscription);

        // Link transaction to subscription
        transaction.setSubscriptionId(subscription.getId());
        transactionRepository.save(transaction);

        logger.info("User {} subscribed to {} plan ({})",
                request.getUserId(), plan.getName(), request.getBillingCycle());

        return subscription;
    }

    @Override
    public UserSubscription getUserActiveSubscription(String userId) {
        return subscriptionRepository.findActiveSubscriptionByUserId(userId)
                .orElse(null);
    }

    @Override
    public UserSubscription cancelSubscription(CancelSubscriptionRequest request) {
        UserSubscription subscription = subscriptionRepository.findActiveSubscriptionByUserId(request.getUserId())
                .orElseThrow(() -> new MethodNotFoundException("No active subscription found for user"));

        subscription.setStatus(UserSubscription.SubscriptionStatus.CANCELLED);
        subscription.setCancelledAt(LocalDateTime.now());
        subscription.setCancellationReason(request.getReason());
        subscription.setAutoRenew(false);

        if (request.getCancelImmediately()) {
            subscription.setEndDate(LocalDateTime.now());
        }

        logger.info("Subscription cancelled for user {}", request.getUserId());
        return subscriptionRepository.save(subscription);
    }

    @Override
    public List<UserSubscription> getUserSubscriptionHistory(String userId) {
        return subscriptionRepository.findByUserId(userId);
    }

    @Override
    public Transaction createTransaction(Transaction transaction) {
        if (transactionRepository.existsByTransactionId(transaction.getTransactionId())) {
            throw new IllegalStateException("Transaction ID already exists");
        }
        return transactionRepository.save(transaction);
    }

    @Override
    public Transaction updateTransactionStatus(String transactionId,
                                               Transaction.TransactionStatus status,
                                               String failureReason) {
        Transaction transaction = transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new MethodNotFoundException("Transaction not found"));

        transaction.setStatus(status);

        if (status == Transaction.TransactionStatus.SUCCESS) {
            transaction.setProcessedAt(LocalDateTime.now());
        } else if (status == Transaction.TransactionStatus.FAILED) {
            transaction.setFailureReason(failureReason);
        } else if (status == Transaction.TransactionStatus.REFUNDED) {
            transaction.setRefundedAt(LocalDateTime.now());
        }

        return transactionRepository.save(transaction);
    }

    @Override
    public Page<Transaction> getUserTransactions(String userId, Pageable pageable) {
        return transactionRepository.findByUserId(userId, pageable);
    }

    @Override
    public Transaction getTransactionById(String transactionId) {
        return transactionRepository.findByTransactionId(transactionId)
                .orElseThrow(() -> new MethodNotFoundException("Transaction not found"));
    }

    @Override
    public void processSubscriptionRenewals() {
        LocalDateTime now = LocalDateTime.now();
        List<UserSubscription> dueSubscriptions =
                subscriptionRepository.findSubscriptionsDueForRenewal(now.plusDays(1));

        for (UserSubscription subscription : dueSubscriptions) {
            try {
                // Process renewal payment
                BigDecimal amount = subscription.getBillingCycle() == UserSubscription.BillingCycle.MONTHLY
                        ? subscription.getPlan().getMonthlyPrice()
                        : subscription.getPlan().getYearlyPrice();

                Transaction transaction = new Transaction(
                        UUID.randomUUID().toString(),
                        subscription.getUserId(),
                        amount,
                        Transaction.TransactionType.SUBSCRIPTION,
                        "Subscription renewal - " + subscription.getPlan().getName()
                );
                transaction.setSubscriptionId(subscription.getId());
                transaction.setStatus(Transaction.TransactionStatus.SUCCESS);
                transaction.setProcessedAt(LocalDateTime.now());

                transactionRepository.save(transaction);

                // Update subscription dates
                if (subscription.getBillingCycle() == UserSubscription.BillingCycle.MONTHLY) {
                    subscription.setEndDate(subscription.getEndDate().plusMonths(1));
                    subscription.setNextBillingDate(subscription.getNextBillingDate().plusMonths(1));
                } else {
                    subscription.setEndDate(subscription.getEndDate().plusYears(1));
                    subscription.setNextBillingDate(subscription.getNextBillingDate().plusYears(1));
                }

                subscriptionRepository.save(subscription);
                logger.info("Renewed subscription for user {}", subscription.getUserId());

            } catch (Exception e) {
                logger.error("Failed to renew subscription for user {}", subscription.getUserId(), e);
            }
        }
    }

    @Override
    public void expireOldSubscriptions() {
        LocalDateTime now = LocalDateTime.now();
        List<UserSubscription> expiredSubscriptions =
                subscriptionRepository.findExpiredSubscriptions(now);

        for (UserSubscription subscription : expiredSubscriptions) {
            subscription.setStatus(UserSubscription.SubscriptionStatus.EXPIRED);
            subscriptionRepository.save(subscription);
            logger.info("Expired subscription for user {}", subscription.getUserId());
        }
    }
}
