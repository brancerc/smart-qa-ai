package com.nttdata.smartqa.service;

import com.nttdata.smartqa.exception.BusinessException;
import com.nttdata.smartqa.exception.ResourceNotFoundException;
import com.nttdata.smartqa.model.Customer;
import com.nttdata.smartqa.model.Transaction;
import com.nttdata.smartqa.repository.TransactionRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

/**
 * Unit tests for TransactionService.
 * Validates business rules: balance check, customer status guard,
 * auto-processing logic, and status transition constraints.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("TransactionService — Unit Tests")
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private TransactionService transactionService;

    // ─── Fixtures ────────────────────────────────────────────────────────────

    private Customer activeCustomer() {
        return Customer.builder()
            .id(1L).name("Jane Doe").email("jane@test.com")
            .rfc("DOEJ123456XYZ").status(Customer.CustomerStatus.ACTIVE)
            .build();
    }

    private Transaction buildTx(Transaction.TransactionType type, BigDecimal amount) {
        return Transaction.builder()
            .amount(amount)
            .type(type)
            .description("Test transaction")
            .build();
    }

    // ─── create — Happy Paths ─────────────────────────────────────────────────

    @Test
    @DisplayName("create DEPOSIT — auto-completes when amount ≤ 50,000")
    void create_deposit_autoCompletes_whenAmountBelowThreshold() {
        Customer customer = activeCustomer();
        Transaction tx = buildTx(Transaction.TransactionType.DEPOSIT, new BigDecimal("1000.00"));
        Transaction saved = buildTx(Transaction.TransactionType.DEPOSIT, new BigDecimal("1000.00"));
        saved.setStatus(Transaction.TransactionStatus.COMPLETED);

        given(customerService.findById(1L)).willReturn(customer);
        given(transactionRepository.save(any())).willReturn(saved);

        Transaction result = transactionService.create(1L, tx);

        assertThat(result.getStatus()).isEqualTo(Transaction.TransactionStatus.COMPLETED);
    }

    @Test
    @DisplayName("create DEPOSIT > 50,000 — stays PENDING for manual review")
    void create_deposit_staysPending_whenAmountAboveThreshold() {
        Customer customer = activeCustomer();
        Transaction tx = buildTx(Transaction.TransactionType.DEPOSIT, new BigDecimal("75000.00"));

        given(customerService.findById(1L)).willReturn(customer);

        // First save (PENDING), second save (process — no change)
        given(transactionRepository.save(any()))
            .willAnswer(inv -> {
                Transaction t = inv.getArgument(0);
                return t; // returns as-is (PENDING stays PENDING)
            });

        Transaction result = transactionService.create(1L, tx);

        assertThat(result.getStatus()).isEqualTo(Transaction.TransactionStatus.PENDING);
    }

    // ─── create — Guard: Customer Status ─────────────────────────────────────

    @Test
    @DisplayName("create — throws BusinessException when customer is INACTIVE")
    void create_throwsException_whenCustomerInactive() {
        Customer inactive = activeCustomer();
        inactive.setStatus(Customer.CustomerStatus.INACTIVE);

        given(customerService.findById(1L)).willReturn(inactive);

        Transaction tx = buildTx(Transaction.TransactionType.PAYMENT, new BigDecimal("500"));

        assertThatThrownBy(() -> transactionService.create(1L, tx))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("INACTIVE");

        then(transactionRepository).should(never()).save(any());
    }

    @Test
    @DisplayName("create — throws BusinessException when customer is SUSPENDED")
    void create_throwsException_whenCustomerSuspended() {
        Customer suspended = activeCustomer();
        suspended.setStatus(Customer.CustomerStatus.SUSPENDED);

        given(customerService.findById(1L)).willReturn(suspended);

        Transaction tx = buildTx(Transaction.TransactionType.TRANSFER, new BigDecimal("200"));

        assertThatThrownBy(() -> transactionService.create(1L, tx))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("SUSPENDED");
    }

    // ─── create — Guard: Insufficient Balance ────────────────────────────────

    @Test
    @DisplayName("create WITHDRAWAL — throws BusinessException when insufficient balance")
    void create_withdrawal_throwsException_whenInsufficientBalance() {
        Customer customer = activeCustomer();
        given(customerService.findById(1L)).willReturn(customer);
        given(transactionRepository.sumCompletedAmountByCustomerId(1L))
            .willReturn(new BigDecimal("500.00")); // balance = 500

        Transaction tx = buildTx(Transaction.TransactionType.WITHDRAWAL, new BigDecimal("1000.00"));

        assertThatThrownBy(() -> transactionService.create(1L, tx))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("Insufficient balance")
            .hasMessageContaining("500");
    }

    @Test
    @DisplayName("create WITHDRAWAL — succeeds when sufficient balance")
    void create_withdrawal_succeeds_whenSufficientBalance() {
        Customer customer = activeCustomer();
        given(customerService.findById(1L)).willReturn(customer);
        given(transactionRepository.sumCompletedAmountByCustomerId(1L))
            .willReturn(new BigDecimal("5000.00")); // balance = 5000

        Transaction tx = buildTx(Transaction.TransactionType.WITHDRAWAL, new BigDecimal("1000.00"));
        given(transactionRepository.save(any())).willAnswer(inv -> inv.getArgument(0));

        assertThatNoException().isThrownBy(() -> transactionService.create(1L, tx));
    }

    // ─── updateStatus ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("updateStatus — throws when transaction is already COMPLETED")
    void updateStatus_throwsException_whenAlreadyCompleted() {
        Transaction tx = buildTx(Transaction.TransactionType.PAYMENT, new BigDecimal("100"));
        tx.setStatus(Transaction.TransactionStatus.COMPLETED);

        given(transactionRepository.findById(1L)).willReturn(Optional.of(tx));

        assertThatThrownBy(() -> transactionService.updateStatus(1L, Transaction.TransactionStatus.FAILED))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("COMPLETED");
    }

    @Test
    @DisplayName("updateStatus — throws when transaction is already CANCELLED")
    void updateStatus_throwsException_whenAlreadyCancelled() {
        Transaction tx = buildTx(Transaction.TransactionType.PAYMENT, new BigDecimal("100"));
        tx.setStatus(Transaction.TransactionStatus.CANCELLED);

        given(transactionRepository.findById(1L)).willReturn(Optional.of(tx));

        assertThatThrownBy(() -> transactionService.updateStatus(1L, Transaction.TransactionStatus.COMPLETED))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("CANCELLED");
    }

    @Test
    @DisplayName("updateStatus — updates PENDING to FAILED successfully")
    void updateStatus_pendingToFailed_succeeds() {
        Transaction tx = buildTx(Transaction.TransactionType.TRANSFER, new BigDecimal("250"));
        tx.setStatus(Transaction.TransactionStatus.PENDING);

        given(transactionRepository.findById(1L)).willReturn(Optional.of(tx));
        given(transactionRepository.save(any())).willReturn(tx);

        Transaction result = transactionService.updateStatus(1L, Transaction.TransactionStatus.FAILED);

        assertThat(result.getStatus()).isEqualTo(Transaction.TransactionStatus.FAILED);
    }

    // ─── getCustomerBalance ──────────────────────────────────────────────────

    @Test
    @DisplayName("getCustomerBalance — returns ZERO when no completed transactions")
    void getBalance_returnsZero_whenNull() {
        given(customerService.findById(1L)).willReturn(activeCustomer());
        given(transactionRepository.sumCompletedAmountByCustomerId(1L)).willReturn(null);

        BigDecimal balance = transactionService.getCustomerBalance(1L);

        assertThat(balance).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("getCustomerBalance — returns correct sum")
    void getBalance_returnsCorrectSum() {
        given(customerService.findById(1L)).willReturn(activeCustomer());
        given(transactionRepository.sumCompletedAmountByCustomerId(1L))
            .willReturn(new BigDecimal("12500.75"));

        BigDecimal balance = transactionService.getCustomerBalance(1L);

        assertThat(balance).isEqualByComparingTo(new BigDecimal("12500.75"));
    }
}
