package com.meetzala.fraud.service;

import com.meetzala.fraud.model.Transaction;
import com.meetzala.fraud.repository.TransactionRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class VelocityService {

    private static final int MAX_TXNS_PER_HOUR = 10;
    private static final int MAX_TXNS_PER_DAY = 50;

    private final TransactionRepository transactionRepository;
    private final StringRedisTemplate redisTemplate;

    public VelocityService(TransactionRepository transactionRepository, StringRedisTemplate redisTemplate) {
        this.transactionRepository = transactionRepository;
        this.redisTemplate = redisTemplate;
    }

    public Double checkVelocity(String accountId, java.math.BigDecimal amount) {
        // Redis-based counter for real-time velocity
        String hourKey = "velocity:hour:" + accountId + ":" + Instant.now().truncatedTo(ChronoUnit.HOURS);
        String dayKey = "velocity:day:" + accountId + ":" + Instant.now().truncatedTo(ChronoUnit.DAYS);

        Long hourCount = redisTemplate.opsForValue().increment(hourKey);
        if (hourCount == 1) {
            redisTemplate.expire(hourKey, 2, TimeUnit.HOURS);
        }

        Long dayCount = redisTemplate.opsForValue().increment(dayKey);
        if (dayCount == 1) {
            redisTemplate.expire(dayKey, 26, TimeUnit.HOURS);
        }

        // Calculate velocity score (0.0 to 1.0)
        double hourRatio = hourCount.doubleValue() / MAX_TXNS_PER_HOUR;
        double dayRatio = dayCount.doubleValue() / MAX_TXNS_PER_DAY;

        double score = Math.min(Math.max(hourRatio, dayRatio), 1.0);

        // Also check recent transactions from DB
        Instant oneHourAgo = Instant.now().minus(1, ChronoUnit.HOURS);
        List<Transaction> recent = transactionRepository.findByAccountIdAfter(accountId, oneHourAgo);
        if (recent.size() > MAX_TXNS_PER_HOUR) {
            score = Math.max(score, 0.8);
        }

        return score;
    }
}