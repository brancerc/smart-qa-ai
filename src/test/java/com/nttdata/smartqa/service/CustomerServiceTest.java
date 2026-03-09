package com.nttdata.smartqa.service;

import com.nttdata.smartqa.exception.BusinessException;
import com.nttdata.smartqa.exception.ResourceNotFoundException;
import com.nttdata.smartqa.model.Customer;
import com.nttdata.smartqa.repository.CustomerRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

/**
 * Unit tests for CustomerService.
 * Uses Mockito to isolate business logic from persistence layer.
 *
 * Coverage targets: ≥ 80% line coverage (enforced by JaCoCo)
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CustomerService — Unit Tests")
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    // ─── Fixtures ────────────────────────────────────────────────────────────

    private Customer buildCustomer(Long id, String email, String rfc) {
        return Customer.builder()
            .id(id)
            .name("Test User")
            .email(email)
            .rfc(rfc)
            .status(Customer.CustomerStatus.ACTIVE)
            .build();
    }

    // ─── findById ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("findById — returns customer when found")
    void findById_returnsCustomer_whenExists() {
        Customer customer = buildCustomer(1L, "user@test.com", "ABCD123456XYZ");
        given(customerRepository.findById(1L)).willReturn(Optional.of(customer));

        Customer result = customerService.findById(1L);

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("user@test.com");
    }

    @Test
    @DisplayName("findById — throws ResourceNotFoundException when not found")
    void findById_throwsException_whenNotFound() {
        given(customerRepository.findById(99L)).willReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.findById(99L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessageContaining("Customer")
            .hasMessageContaining("99");
    }

    // ─── create ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("create — saves and returns customer when data is unique")
    void create_savesCustomer_whenUnique() {
        Customer input = buildCustomer(null, "new@test.com", "ABCD123456XYZ");
        Customer saved  = buildCustomer(1L,  "new@test.com", "ABCD123456XYZ");

        given(customerRepository.existsByEmail("new@test.com")).willReturn(false);
        given(customerRepository.existsByRfc("ABCD123456XYZ")).willReturn(false);
        given(customerRepository.save(input)).willReturn(saved);

        Customer result = customerService.create(input);

        assertThat(result.getId()).isEqualTo(1L);
        then(customerRepository).should(times(1)).save(input);
    }

    @Test
    @DisplayName("create — throws BusinessException when email is already registered")
    void create_throwsException_whenEmailDuplicated() {
        Customer input = buildCustomer(null, "dup@test.com", "ABCD123456XYZ");
        given(customerRepository.existsByEmail("dup@test.com")).willReturn(true);

        assertThatThrownBy(() -> customerService.create(input))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("Email already registered");

        then(customerRepository).should(never()).save(any());
    }

    @Test
    @DisplayName("create — throws BusinessException when RFC is already registered")
    void create_throwsException_whenRfcDuplicated() {
        Customer input = buildCustomer(null, "unique@test.com", "ABCD123456XYZ");
        given(customerRepository.existsByEmail("unique@test.com")).willReturn(false);
        given(customerRepository.existsByRfc("ABCD123456XYZ")).willReturn(true);

        assertThatThrownBy(() -> customerService.create(input))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("RFC already registered");
    }

    // ─── delete ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("delete — removes customer when no transactions exist")
    void delete_removesCustomer_whenNoTransactions() {
        Customer customer = buildCustomer(1L, "del@test.com", "ABCD123456XYZ");
        given(customerRepository.findById(1L)).willReturn(Optional.of(customer));
        given(customerRepository.countTransactionsByCustomerId(1L)).willReturn(0L);

        customerService.delete(1L);

        then(customerRepository).should(times(1)).delete(customer);
    }

    @Test
    @DisplayName("delete — throws BusinessException when customer has transactions")
    void delete_throwsException_whenHasTransactions() {
        Customer customer = buildCustomer(1L, "del@test.com", "ABCD123456XYZ");
        given(customerRepository.findById(1L)).willReturn(Optional.of(customer));
        given(customerRepository.countTransactionsByCustomerId(1L)).willReturn(3L);

        assertThatThrownBy(() -> customerService.delete(1L))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("existing transactions")
            .hasMessageContaining("3");

        then(customerRepository).should(never()).delete(any());
    }

    // ─── updateStatus ────────────────────────────────────────────────────────

    @ParameterizedTest
    @EnumSource(Customer.CustomerStatus.class)
    @DisplayName("updateStatus — updates to all valid statuses")
    void updateStatus_updatesCorrectly(Customer.CustomerStatus status) {
        Customer customer = buildCustomer(1L, "s@test.com", "ABCD123456XYZ");
        given(customerRepository.findById(1L)).willReturn(Optional.of(customer));
        given(customerRepository.save(any())).willReturn(customer);

        customerService.updateStatus(1L, status);

        assertThat(customer.getStatus()).isEqualTo(status);
        then(customerRepository).should().save(customer);
    }

    // ─── findAll / searchByName ───────────────────────────────────────────────

    @Test
    @DisplayName("findAll — returns all customers from repository")
    void findAll_returnsAll() {
        List<Customer> customers = List.of(
            buildCustomer(1L, "a@test.com", "AAAA123456AA1"),
            buildCustomer(2L, "b@test.com", "BBBB123456BB1")
        );
        given(customerRepository.findAll()).willReturn(customers);

        List<Customer> result = customerService.findAll();

        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("searchByName — delegates to repository search")
    void searchByName_delegatesToRepository() {
        given(customerRepository.searchByName("Juan")).willReturn(List.of());
        customerService.searchByName("Juan");
        then(customerRepository).should().searchByName("Juan");
    }
}
