package com.smartbank.web;

import com.smartbank.model.*;
import com.smartbank.repo.*;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/admin") public class AdminController {
    private final UserRepository users;
    private final AccountRepository accounts;
    private final TransactionRepository txs;

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        var m = new LinkedHashMap<String, Object>();
        m.put("users", users.count());
        m.put("accounts", accounts.count());
        m.put("totalBalance", accounts.totalBalance());
        m.put("transactions", txs.count());
        m.put("transferVolume", txs.transferVolume());
        m.put("flagged", txs.countByStatus("FLAGGED"));
        m.put("blocked", txs.countByStatus("BLOCKED"));
        return m;
    }

    @GetMapping("/users") public List<User> users() { return users.findAll(); }

    @PostMapping("/users/{id}/toggle")
    public User toggle(@PathVariable Long id) {
        var u = users.findById(id).orElseThrow(() -> ApiException.bad("User not found"));
        if ("ADMIN".equals(u.getRole())) throw ApiException.bad("Admin profiles cannot be disabled");
        u.setEnabled(!u.isEnabled());
        return users.save(u);
    }

    @GetMapping("/accounts") public List<Account> accounts() { return accounts.findAll(); }

    @PostMapping("/accounts/{id}/status")
    public Account status(@PathVariable Long id, @Valid @RequestBody Dtos.StatusReq r) {
        var a = accounts.findById(id).orElseThrow(() -> ApiException.bad("Account not found"));
        a.setStatus(r.status());
        return accounts.save(a);
    }

    @GetMapping("/transactions")
    public List<BankTransaction> transactions(@RequestParam(defaultValue = "false") boolean riskOnly) {
        return riskOnly ? txs.findByStatusInOrderByCreatedAtDesc(List.of("FLAGGED", "BLOCKED"))
                        : txs.findAllByOrderByCreatedAtDesc(PageRequest.of(0, 300));
    }

    @PostMapping("/transactions/{id}/review")
    public BankTransaction review(@PathVariable Long id) {
        var t = txs.findById(id).orElseThrow(() -> ApiException.bad("Transaction not found"));
        t.setReviewed(true);
        return txs.save(t);
    }


    public AdminController(UserRepository users, AccountRepository accounts, TransactionRepository txs) { this.users = users; this.accounts = accounts; this.txs = txs; }
}
