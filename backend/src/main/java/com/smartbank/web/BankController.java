package com.smartbank.web;

import com.smartbank.model.*;
import com.smartbank.repo.*;
import com.smartbank.service.*;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api") public class BankController {
    private final UserRepository users;
    private final AccountRepository accounts;
    private final TransactionRepository txs;
    private final AccountService accountService;
    private final TransferService transfers;

    private User me(Principal p) { return users.findByEmail(p.getName()).orElseThrow(); }

    @GetMapping("/accounts")
    public List<Account> myAccounts(Principal p) { return accounts.findByUser(me(p)); }

    @PostMapping("/accounts")
    public Account open(Principal p, @Valid @RequestBody Dtos.OpenAccountReq r) {
        return accountService.open(me(p), r.type());
    }

    @PostMapping("/accounts/{id}/deposit")
    public BankTransaction deposit(Principal p, @PathVariable Long id, @Valid @RequestBody Dtos.DepositReq r) {
        return accountService.deposit(me(p), id, r.amount());
    }

    @PostMapping("/transfers")
    public BankTransaction transfer(Principal p, @Valid @RequestBody Dtos.TransferReq r) {
        return transfers.transfer(me(p), r);
    }

    @GetMapping("/transactions")
    public List<BankTransaction> history(Principal p) {
        var nums = accounts.findByUser(me(p)).stream().map(Account::getAccountNumber).toList();
        if (nums.isEmpty()) return List.of();
        return txs.findByFromAccountInOrToAccountInOrderByCreatedAtDesc(nums, nums, PageRequest.of(0, 300));
    }


    public BankController(UserRepository users, AccountRepository accounts, TransactionRepository txs, AccountService accountService, TransferService transfers) { this.users = users; this.accounts = accounts; this.txs = txs; this.accountService = accountService; this.transfers = transfers; }
}
