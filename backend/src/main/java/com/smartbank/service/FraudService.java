package com.smartbank.service;

import com.smartbank.model.Account;
import com.smartbank.repo.TransactionRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import org.springframework.stereotype.Service;

/**
 * Rule-based risk scoring. Each rule adds points; the total (max 100) decides the outcome:
 * below flag threshold -> COMPLETED; flag..block-1 -> FLAGGED (executed, queued for admin review);
 * at or above block threshold -> BLOCKED (money does not move).
 */
@Service public class FraudService {
    private final TransactionRepository txs;

    public record Result(int score, String reason) {}

    public Result evaluate(Account from, String toNumber, BigDecimal amount) {
        int score = 0;
        List<String> why = new ArrayList<>();
        var now = LocalDateTime.now();

        if (amount.compareTo(new BigDecimal("100000")) >= 0) { score += 40; why.add("Very large amount"); }
        else if (amount.compareTo(new BigDecimal("25000")) >= 0) { score += 20; why.add("Large amount"); }

        Double avg = txs.averageSent(from.getAccountNumber());
        if (avg != null && avg > 0 && amount.doubleValue() > avg * 5) { score += 25; why.add("More than 5x the usual transfer"); }

        if (txs.countByFromAccountAndCreatedAtAfter(from.getAccountNumber(), now.minusMinutes(10)) >= 3) {
            score += 30; why.add("Rapid repeated transfers");
        }
        boolean known = txs.existsByFromAccountAndToAccountAndStatusNot(from.getAccountNumber(), toNumber, "BLOCKED");
        if (!known && amount.compareTo(new BigDecimal("10000")) >= 0) { score += 15; why.add("New recipient, large amount"); }

        if (now.getHour() < 5) { score += 10; why.add("Unusual hour"); }
        if (amount.compareTo(from.getBalance().multiply(new BigDecimal("0.9"))) > 0) { score += 15; why.add("Drains over 90% of balance"); }

        return new Result(Math.min(score, 100), String.join("; ", why));
    }


    public FraudService(TransactionRepository txs) { this.txs = txs; }
}
