package com.nttdata.smartqa.dto;

import com.nttdata.smartqa.model.Customer;
import com.nttdata.smartqa.model.Transaction;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Dtos {

    public static class CustomerRequest {
        public String name;
        public String email;
        public String rfc;
    }

    public static class CustomerResponse {
        public Long id;
        public String name;
        public String email;
        public String rfc;
        public Customer.CustomerStatus status;
        public LocalDateTime createdAt;
        public int totalTransactions;
    }

    public static class TransactionRequest {
        public BigDecimal amount;
        public Transaction.TransactionType type;
        public String description;
        public Long customerId;
    }

    public static class TransactionResponse {
        public Long id;
        public BigDecimal amount;
        public Transaction.TransactionType type;
        public Transaction.TransactionStatus status;
        public String description;
        public LocalDateTime createdAt;
        public Long customerId;
        public String customerName;
    }
}