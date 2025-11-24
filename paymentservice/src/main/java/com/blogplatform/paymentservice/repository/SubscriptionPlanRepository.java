package com.blogplatform.paymentservice.repository;

import com.blogplatform.paymentservice.model.SubscriptionPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionPlanRepository extends JpaRepository<SubscriptionPlan, Long> {

    Optional<SubscriptionPlan> findByPlanType(SubscriptionPlan.PlanType planType);

    List<SubscriptionPlan> findByIsActiveTrue();

    boolean existsByPlanType(SubscriptionPlan.PlanType planType);
}
