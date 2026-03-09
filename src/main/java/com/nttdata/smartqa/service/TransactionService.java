package com.nttdata.smartqa.service;

import com.nttdata.smartqa.exception.BusinessException;
import com.nttdata.smartqa.exception.ResourceNotFoundException;
import com.nttdata.smartqa.model.Customer;
import com.nttdata.smartqa.model.Transaction;
import com.nttdata.smartqa.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class TransactionService {

    private static final Logger log = LoggerFactory.getLogger(TransactionService.class);
    private final TransactionRepository transactionRepository;
    private final CustomerService customerService;

    public TransactionService(TransactionRepository transactionRepository,
                               CustomerService customerService) {
        this.transactionRepository = transactionRepository;
        this.customerService = customerService;
    }

    public List<Transaction> findAll() {
        return transactionRepository.findAll();
    }

    public Transaction findById(Long id) {
        return transactionRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Transaction", "id", id));
    }

    public List<Transaction> findByCustomerId(Long customerId) {
        customerService.findById(customerId);
        return transactionRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    public List<Transaction> findByStatus(Transaction.TransactionStatus status) {
        return transactionRepository.findByStatus(status);
    }

    @Transactional
    public Transaction create(Long customerId, Transaction transaction) {
        log.info("Creating {} transaction for customer {}", transaction.getType(), customerId);
        Customer customer = customerService.findById(customerId);
        if (customer.getStatus() != Customer.CustomerStatus.ACTIVE) {
            throw new BusinessException(
                "Cannot process transaction: customer is " + customer.getStatus());
        }
        if (transaction.getType() == Transaction.TransactionType.WITHDRAWAL) {
            validateSufficientBalance(customerId, transaction.getAmount());
        }
        transaction.setCustomer(customer);
        transaction.setStatus(Transaction.TransactionStatus.PENDING);
        Transaction saved = transactionRepository.save(transaction);
        processTransaction(saved);
        log.info("Transaction {} created with status {}", saved.getId(), saved.getStatus());
        return saved;
    }

    @Transactional
    public Transaction updateStatus(Long id, Transaction.TransactionStatus newStatus) {
        Transaction transaction = findById(id);
        if (transaction.getStatus() == Transaction.TransactionStatus.COMPLETED ||
            transaction.getStatus() == Transaction.TransactionStatus.CANCELLED) {
            throw new BusinessException(
                "Cannot modify transaction in status: " + transaction.getStatus());
        }
        transaction.setStatus(newStatus);
        return transactionRepository.save(transaction);
    }

    public BigDecimal getCustomerBalance(Long customerId) {
        customerService.findById(customerId);
        BigDecimal balance = transactionRepository.sumCompletedAmountByCustomerId(customerId);
        return balance != null ? balance : BigDecimal.ZERO;
    }

    public Map<String, Object> getStats() {
        List<Object[]> raw = transactionRepository.getTransactionStats();
        long total = transactionRepository.count();
        return Map.of(
            "totalTransactions", total,
            "byType", raw.stream().map(r -> Map.of(
                "type", r[0], "count", r[1], "totalAmount", r[2]
            )).toList()
        );
    }

    private void processTransaction(Transaction transaction) {
        if (transaction.getAmount().compareTo(new BigDecimal("50000")) <= 0) {
            transaction.setStatus(Transaction.TransactionStatus.COMPLETED);
            transactionRepository.save(transaction);
        }
    }

    private void validateSufficientBalance(Long customerId, BigDecimal withdrawalAmount) {
        BigDecimal balance = getCustomerBalance(customerId);
        if (balance.compareTo(withdrawalAmount) < 0) {
            throw new BusinessException(
                "Insufficient balance. Available: " + balance + ", Requested: " + withdrawalAmount);
        }
    }
}