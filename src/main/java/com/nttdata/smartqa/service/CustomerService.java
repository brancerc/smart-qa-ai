package com.nttdata.smartqa.service;

import com.nttdata.smartqa.exception.BusinessException;
import com.nttdata.smartqa.exception.ResourceNotFoundException;
import com.nttdata.smartqa.model.Customer;
import com.nttdata.smartqa.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    public Customer findById(Long id) {
        log.info("Fetching customer with id: {}", id);
        return customerRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));
    }

    public Customer findByEmail(String email) {
        return customerRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("Customer", "email", email));
    }

    public List<Customer> findByStatus(Customer.CustomerStatus status) {
        return customerRepository.findByStatus(status);
    }

    public List<Customer> searchByName(String name) {
        return customerRepository.searchByName(name);
    }

    @Transactional
    public Customer create(Customer customer) {
        log.info("Creating customer with email: {}", customer.getEmail());
        validateUniqueness(customer);
        Customer saved = customerRepository.save(customer);
        log.info("Customer created with id: {}", saved.getId());
        return saved;
    }

    @Transactional
    public Customer update(Long id, Customer updatedData) {
        Customer existing = findById(id);
        if (!existing.getEmail().equals(updatedData.getEmail()) &&
            customerRepository.existsByEmail(updatedData.getEmail())) {
            throw new BusinessException("Email already registered: " + updatedData.getEmail());
        }
        existing.setName(updatedData.getName());
        existing.setEmail(updatedData.getEmail());
        return customerRepository.save(existing);
    }

    @Transactional
    public void updateStatus(Long id, Customer.CustomerStatus newStatus) {
        Customer customer = findById(id);
        customer.setStatus(newStatus);
        customerRepository.save(customer);
        log.info("Customer {} status changed to {}", id, newStatus);
    }

    @Transactional
    public void delete(Long id) {
        Customer customer = findById(id);
        long txCount = customerRepository.countTransactionsByCustomerId(id);
        if (txCount > 0) {
            throw new BusinessException(
                "Cannot delete customer with existing transactions. Found: " + txCount);
        }
        customerRepository.delete(customer);
        log.info("Customer {} deleted", id);
    }

    private void validateUniqueness(Customer customer) {
        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new BusinessException("Email already registered: " + customer.getEmail());
        }
        if (customerRepository.existsByRfc(customer.getRfc())) {
            throw new BusinessException("RFC already registered: " + customer.getRfc());
        }
    }
}