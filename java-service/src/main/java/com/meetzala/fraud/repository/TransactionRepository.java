package com.meetzala.fraud.repository;

import com.meetzala.fraud.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByTransactionId(String transactionId);

    List<Transaction> findByAccountId(String accountId);

    @Query("SELECT t FROM Transaction t WHERE t.accountId = ?1 AND t.transactionTime >= ?2")
    List<Transaction> findByAccountIdAfter(String accountId, java.time.Instant time);

    boolean existsByTransactionId(String transactionId);
}