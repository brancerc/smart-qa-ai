package com.nttdata.smartqa.repository;

import com.nttdata.smartqa.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByEmail(String email);

    Optional<Customer> findByRfc(String rfc);

    boolean existsByEmail(String email);

    boolean existsByRfc(String rfc);

    List<Customer> findByStatus(Customer.CustomerStatus status);

    @Query("SELECT c FROM Customer c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Customer> searchByName(String name);

    @Query("SELECT COUNT(t) FROM Transaction t WHERE t.customer.id = :customerId")
    long countTransactionsByCustomerId(Long customerId);
}
