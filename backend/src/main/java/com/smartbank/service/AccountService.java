package com.smartbank.service;

import com.smartbank.model.*;
import com.smartbank.repo.*;
import com.smartbank.web.ApiException;
import java.math.BigDecimal;
import java.security.SecureRandom;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service public class AccountService {
    private final AccountRepository accounts;
    private final TransactionRepository txs;
    private final SecureRandom rnd = new SecureRandom();

    public Account open(User owner, String type) {
        var a = new Account();
        a.setUser(owner);
        a.setType(type == null ? "SAVINGS" : type);
        String n;
        do { n = "SB" + String.format("%010d", Math.abs(rnd.nextLong() % 10_000_000_000L)); }
        while (accounts.existsByAccountNumber(n));
        a.setAccountNumber(n);
        return accounts.save(a);
    }

    /** Demo-only cash deposit so new accounts can be funded without a payment gateway. */
    @Transactional
    public BankTransaction deposit(User owner, Long accountId, BigDecimal amount) {
        var a = accounts.findById(accountId).filter(x -> x.getUser().getId().equals(owner.getId()))
            .orElseThrow(() -> ApiException.bad("Account not found"));
        a = accounts.lockByNumber(a.getAccountNumber()).orElseThrow();
        if (!"ACTIVE".equals(a.getStatus())) throw ApiException.bad("This account is frozen. Contact support.");
        a.setBalance(a.getBalance().add(amount));
        var t = new BankTransaction();
        t.setFromAccount("CASH"); t.setToAccount(a.getAccountNumber());
        t.setAmount(amount); t.setType("DEPOSIT"); t.setStatus("COMPLETED"); t.setNote("Cash deposit");
        return txs.save(t);
    }


    public AccountService(AccountRepository accounts, TransactionRepository txs) { this.accounts = accounts; this.txs = txs; }
}
