package com.blogplatform.paymentservice.repository;

import com.blogplatform.paymentservice.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByTransactionId(String transactionId);

    Page<Transaction> findByUserId(String userId, Pageable pageable);

    List<Transaction> findByUserIdAndStatus(String userId, Transaction.TransactionStatus status);

    List<Transaction> findBySubscriptionId(Long subscriptionId);

    @Query("SELECT t FROM Transaction t WHERE t.userId = ?1 AND t.createdAt BETWEEN ?2 AND ?3")
    List<Transaction> findTransactionsByUserAndDateRange(String userId, LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT t FROM Transaction t WHERE t.status = ?1 AND t.createdAt >= ?2")
    List<Transaction> findRecentTransactionsByStatus(Transaction.TransactionStatus status, LocalDateTime since);

    boolean existsByTransactionId(String transactionId);
}
