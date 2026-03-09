package com.nttdata.smartqa.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100)
    @Column(nullable = false)
    private String name;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank(message = "RFC is required")
    @Pattern(regexp = "^[A-Z]{4}[0-9]{6}[A-Z0-9]{3}$", message = "Invalid RFC format")
    @Column(unique = true, nullable = false, length = 13)
    private String rfc;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CustomerStatus status = CustomerStatus.ACTIVE;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Transaction> transactions = new ArrayList<>();

    public Customer() {}

    public Customer(Long id, String name, String email, String rfc, CustomerStatus status) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.rfc = rfc;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }

    // Getters
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getRfc() { return rfc; }
    public CustomerStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<Transaction> getTransactions() { return transactions; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setRfc(String rfc) { this.rfc = rfc; }
    public void setStatus(CustomerStatus status) { this.status = status; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setTransactions(List<Transaction> transactions) { this.transactions = transactions; }

    // Builder
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String name;
        private String email;
        private String rfc;
        private CustomerStatus status = CustomerStatus.ACTIVE;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder email(String email) { this.email = email; return this; }
        public Builder rfc(String rfc) { this.rfc = rfc; return this; }
        public Builder status(CustomerStatus status) { this.status = status; return this; }

        public Customer build() {
            Customer c = new Customer();
            c.id = this.id;
            c.name = this.name;
            c.email = this.email;
            c.rfc = this.rfc;
            c.status = this.status;
            c.createdAt = LocalDateTime.now();
            return c;
        }
    }

    public enum CustomerStatus {
        ACTIVE, INACTIVE, SUSPENDED
    }
}