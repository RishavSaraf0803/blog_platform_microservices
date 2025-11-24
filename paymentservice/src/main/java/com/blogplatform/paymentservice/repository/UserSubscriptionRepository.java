package com.blogplatform.paymentservice.repository;

import com.blogplatform.paymentservice.model.UserSubscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserSubscriptionRepository extends JpaRepository<UserSubscription, Long> {

    Optional<UserSubscription> findByUserIdAndStatus(String userId, UserSubscription.SubscriptionStatus status);

    List<UserSubscription> findByUserId(String userId);

    @Query("SELECT us FROM UserSubscription us WHERE us.userId = ?1 AND us.status = 'ACTIVE'")
    Optional<UserSubscription> findActiveSubscriptionByUserId(String userId);

    @Query("SELECT us FROM UserSubscription us WHERE us.nextBillingDate <= ?1 AND us.status = 'ACTIVE' AND us.autoRenew = true")
    List<UserSubscription> findSubscriptionsDueForRenewal(LocalDateTime date);

    @Query("SELECT us FROM UserSubscription us WHERE us.endDate <= ?1 AND us.status = 'ACTIVE'")
    List<UserSubscription> findExpiredSubscriptions(LocalDateTime date);

    boolean existsByUserIdAndStatus(String userId, UserSubscription.SubscriptionStatus status);
}
