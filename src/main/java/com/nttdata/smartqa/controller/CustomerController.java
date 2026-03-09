package com.nttdata.smartqa.controller;

import com.nttdata.smartqa.model.Customer;
import com.nttdata.smartqa.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Customers", description = "Customer management endpoints")
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    @Operation(summary = "List all customers")
    public ResponseEntity<List<Customer>> getAll(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search) {

        if (search != null && !search.isBlank()) {
            return ResponseEntity.ok(customerService.searchByName(search));
        }
        if (status != null) {
            Customer.CustomerStatus cs = Customer.CustomerStatus.valueOf(status.toUpperCase());
            return ResponseEntity.ok(customerService.findByStatus(cs));
        }
        return ResponseEntity.ok(customerService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get customer by ID")
    public ResponseEntity<Customer> getById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Create a new customer")
    public ResponseEntity<Customer> create(@Valid @RequestBody Customer customer) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.create(customer));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update customer data")
    public ResponseEntity<Customer> update(@PathVariable Long id,
                                           @Valid @RequestBody Customer customer) {
        return ResponseEntity.ok(customerService.update(id, customer));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update customer status")
    public ResponseEntity<Map<String, String>> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        Customer.CustomerStatus cs = Customer.CustomerStatus.valueOf(status.toUpperCase());
        customerService.updateStatus(id, cs);
        return ResponseEntity.ok(Map.of(
            "message", "Status updated successfully",
            "newStatus", cs.name()
        ));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a customer (only if no transactions)")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Customer deleted successfully"));
    }
}
