package com.nttdata.smartqa.repository;

import com.nttdata.smartqa.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByCustomerId(Long customerId);

    List<Transaction> findByStatus(Transaction.TransactionStatus status);

    List<Transaction> findByType(Transaction.TransactionType type);

    List<Transaction> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.customer.id = :customerId AND t.status = 'COMPLETED'")
    BigDecimal sumCompletedAmountByCustomerId(Long customerId);

    @Query("SELECT t.type, COUNT(t), SUM(t.amount) FROM Transaction t GROUP BY t.type")
    List<Object[]> getTransactionStats();
}
