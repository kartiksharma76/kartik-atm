package com.kartik.atm.controller;

import com.kartik.atm.dto.ApiResponse;
import com.kartik.atm.dto.TransferRequest;
import com.kartik.atm.model.*;
import com.kartik.atm.service.*;
import com.kartik.atm.util.CurrencyFormatter;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired private UserService userService;
    @Autowired private AccountService accountService;
    @Autowired private TransactionService txService;

    // ─── Public ──────────────────────────────────────────────────────────────

    @GetMapping("/public/health")
    public ResponseEntity<ApiResponse<Map<String, String>>> health() {
        return ResponseEntity.ok(ApiResponse.ok("Service is running",
                Map.of("service", "KartikATM", "version", "1.0.0", "status", "UP")));
    }

    // ─── User endpoints ───────────────────────────────────────────────────────

    @GetMapping("/user/balance/{accountId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBalance(
            @PathVariable Long accountId, Authentication auth) {
        try {
            User user = userService.findByUsername(auth.getName()).orElseThrow();
            Account acc = accountService.findById(accountId).orElseThrow();

            if (!acc.getUser().getId().equals(user.getId()))
                return ResponseEntity.status(403).body(ApiResponse.error("Unauthorized access"));

            return ResponseEntity.ok(ApiResponse.ok("Balance retrieved", Map.of(
                    "accountNumber", acc.getAccountNumber(),
                    "accountType",   acc.getAccountType(),
                    "balance",       acc.getBalance(),
                    "balanceFormatted", CurrencyFormatter.format(acc.getBalance()),
                    "status",        acc.getStatus()
            )));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/user/quick-transfer")
    public ResponseEntity<ApiResponse<Map<String, String>>> quickTransfer(
            @Valid @RequestBody TransferRequest req, Authentication auth) {
        try {
            // Verify the source account belongs to the logged-in user
            User user = userService.findByUsername(auth.getName()).orElseThrow();
            Account from = accountService.findById(req.getFromAccountId()).orElseThrow();
            if (!from.getUser().getId().equals(user.getId()))
                return ResponseEntity.status(403).body(ApiResponse.error("Unauthorized access"));

            Transaction tx = txService.transfer(
                    req.getFromAccountId(),
                    req.getToAccountNumber(),
                    req.getAmount(),
                    req.getDescription() != null ? req.getDescription() : "Quick Transfer"
            );

            return ResponseEntity.ok(ApiResponse.ok("Transfer successful", Map.of(
                    "transactionId", tx.getTransactionId(),
                    "amount",        CurrencyFormatter.format(req.getAmount()),
                    "to",            req.getToAccountNumber()
            )));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/user/accounts")
    public ResponseEntity<ApiResponse<Object>> getUserAccounts(Authentication auth) {
        try {
            User user = userService.findByUsername(auth.getName()).orElseThrow();
            var accounts = accountService.findByUser(user).stream().map(acc -> Map.of(
                    "id",            acc.getId(),
                    "accountNumber", acc.getAccountNumber(),
                    "accountType",   acc.getAccountType(),
                    "balance",       acc.getBalance(),
                    "balanceFormatted", CurrencyFormatter.format(acc.getBalance()),
                    "status",        acc.getStatus()
            )).toList();
            return ResponseEntity.ok(ApiResponse.ok("Accounts retrieved", accounts));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
