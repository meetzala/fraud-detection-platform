package com.meetzala.fraud.repository;

import com.meetzala.fraud.model.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {

    List<Alert> findByAccountId(String accountId);

    List<Alert> findByResolvedFalse();
}