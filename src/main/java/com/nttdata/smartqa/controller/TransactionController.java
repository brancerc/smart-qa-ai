package com.nttdata.smartqa.controller;

import com.nttdata.smartqa.model.Transaction;
import com.nttdata.smartqa.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Financial transaction endpoints")
public class TransactionController {

    private final TransactionService transactionService;

    @GetMapping("/transactions")
    @Operation(summary = "List all transactions")
    public ResponseEntity<List<Transaction>> getAll(
            @RequestParam(required = false) String status) {

        if (status != null) {
            Transaction.TransactionStatus ts = Transaction.TransactionStatus.valueOf(status.toUpperCase());
            return ResponseEntity.ok(transactionService.findByStatus(ts));
        }
        return ResponseEntity.ok(transactionService.findAll());
    }

    @GetMapping("/transactions/{id}")
    @Operation(summary = "Get transaction by ID")
    public ResponseEntity<Transaction> getById(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.findById(id));
    }

    @GetMapping("/customers/{customerId}/transactions")
    @Operation(summary = "Get all transactions for a customer")
    public ResponseEntity<List<Transaction>> getByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(transactionService.findByCustomerId(customerId));
    }

    @PostMapping("/customers/{customerId}/transactions")
    @Operation(summary = "Create a new transaction for a customer")
    public ResponseEntity<Transaction> create(@PathVariable Long customerId,
                                              @Valid @RequestBody Transaction transaction) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(transactionService.create(customerId, transaction));
    }

    @PatchMapping("/transactions/{id}/status")
    @Operation(summary = "Update transaction status")
    public ResponseEntity<Transaction> updateStatus(@PathVariable Long id,
                                                    @RequestParam String status) {
        Transaction.TransactionStatus ts = Transaction.TransactionStatus.valueOf(status.toUpperCase());
        return ResponseEntity.ok(transactionService.updateStatus(id, ts));
    }

    @GetMapping("/customers/{customerId}/balance")
    @Operation(summary = "Get customer's completed transaction balance")
    public ResponseEntity<Map<String, Object>> getBalance(@PathVariable Long customerId) {
        BigDecimal balance = transactionService.getCustomerBalance(customerId);
        return ResponseEntity.ok(Map.of(
            "customerId", customerId,
            "balance", balance,
            "currency", "MXN"
        ));
    }

    @GetMapping("/transactions/stats")
    @Operation(summary = "Get transaction statistics")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(transactionService.getStats());
    }
}
