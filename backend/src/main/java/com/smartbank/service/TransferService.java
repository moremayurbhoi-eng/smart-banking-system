package com.smartbank.service;

import com.smartbank.model.*;
import com.smartbank.repo.*;
import com.smartbank.web.*;
import java.util.HashMap;
import java.util.stream.Stream;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service public class TransferService {
    private final AccountRepository accounts;
    private final TransactionRepository txs;
    private final FraudService fraud;
    @Value("${app.fraud.flag-threshold}") private int flagAt;
    @Value("${app.fraud.block-threshold}") private int blockAt;

    @Transactional
    public BankTransaction transfer(User user, Dtos.TransferReq req) {
        if (req.fromAccount().equals(req.toAccount())) throw ApiException.bad("Choose a different recipient account");

        // Lock both rows in a fixed order so two opposite transfers cannot deadlock.
        var locked = new HashMap<String, Account>();
        for (String n : Stream.of(req.fromAccount(), req.toAccount()).sorted().toList()) {
            locked.put(n, accounts.lockByNumber(n).orElseThrow(() -> ApiException.bad("Account " + n + " does not exist")));
        }
        Account from = locked.get(req.fromAccount()), to = locked.get(req.toAccount());

        if (!from.getUser().getId().equals(user.getId())) throw ApiException.bad("You can only send from your own accounts");
        if (!"ACTIVE".equals(from.getStatus())) throw ApiException.bad("Your account is frozen. Contact support.");
        if (!"ACTIVE".equals(to.getStatus())) throw ApiException.bad("The recipient account cannot receive funds right now");
        if (from.getBalance().compareTo(req.amount()) < 0) throw ApiException.bad("Insufficient balance");

        var risk = fraud.evaluate(from, to.getAccountNumber(), req.amount());
        var t = new BankTransaction();
        t.setFromAccount(from.getAccountNumber()); t.setToAccount(to.getAccountNumber());
        t.setAmount(req.amount()); t.setType("TRANSFER"); t.setNote(req.note());
        t.setFraudScore(risk.score()); t.setFraudReason(risk.reason());

        if (risk.score() >= blockAt) {
            t.setStatus("BLOCKED");
        } else {
            from.setBalance(from.getBalance().subtract(req.amount()));
            to.setBalance(to.getBalance().add(req.amount()));
            t.setStatus(risk.score() >= flagAt ? "FLAGGED" : "COMPLETED");
        }
        return txs.save(t);
    }


    public TransferService(AccountRepository accounts, TransactionRepository txs, FraudService fraud) { this.accounts = accounts; this.txs = txs; this.fraud = fraud; }
}
