package com.nttdata.smartqa.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.nttdata.smartqa.model.Customer;
import com.nttdata.smartqa.service.CustomerService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for CustomerController using MockMvc.
 * Validates HTTP layer: request mapping, response codes, and JSON structure.
 */
@WebMvcTest(CustomerController.class)
@DisplayName("CustomerController — Integration Tests")
class CustomerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CustomerService customerService;

    @Autowired
    private ObjectMapper objectMapper;

    // ─── Fixtures ────────────────────────────────────────────────────────────

    private Customer sampleCustomer() {
        return Customer.builder()
            .id(1L).name("María García")
            .email("maria@nttdata.com").rfc("GARM980101XY1")
            .status(Customer.CustomerStatus.ACTIVE)
            .build();
    }

    // ─── GET /api/v1/customers ───────────────────────────────────────────────

    @Test
    @DisplayName("GET /customers — returns 200 with list")
    void getAll_returns200() throws Exception {
        given(customerService.findAll()).willReturn(List.of(sampleCustomer()));

        mockMvc.perform(get("/api/v1/customers"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$[0].email").value("maria@nttdata.com"));
    }

    @Test
    @DisplayName("GET /customers?search=María — delegates to searchByName")
    void getAll_withSearch_delegatesToSearch() throws Exception {
        given(customerService.searchByName("María")).willReturn(List.of(sampleCustomer()));

        mockMvc.perform(get("/api/v1/customers").param("search", "María"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].name").value("María García"));
    }

    // ─── GET /api/v1/customers/{id} ──────────────────────────────────────────

    @Test
    @DisplayName("GET /customers/1 — returns 200 when found")
    void getById_returns200_whenFound() throws Exception {
        given(customerService.findById(1L)).willReturn(sampleCustomer());

        mockMvc.perform(get("/api/v1/customers/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.rfc").value("GARM980101XY1"));
    }

    // ─── POST /api/v1/customers ──────────────────────────────────────────────

    @Test
    @DisplayName("POST /customers — returns 201 with valid payload")
    void create_returns201_whenValid() throws Exception {
        Customer input = sampleCustomer();
        input.setId(null);
        given(customerService.create(any())).willReturn(sampleCustomer());

        mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(input)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("POST /customers — returns 400 when email is missing")
    void create_returns400_whenEmailMissing() throws Exception {
        Customer invalid = Customer.builder()
            .name("Sin Email").rfc("ABCD123456XYZ").build();

        mockMvc.perform(post("/api/v1/customers")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalid)))
            .andExpect(status().isBadRequest());
    }

    // ─── PATCH /api/v1/customers/{id}/status ────────────────────────────────

    @Test
    @DisplayName("PATCH /customers/1/status?status=SUSPENDED — returns 200")
    void updateStatus_returns200() throws Exception {
        willDoNothing().given(customerService).updateStatus(1L, Customer.CustomerStatus.SUSPENDED);

        mockMvc.perform(patch("/api/v1/customers/1/status").param("status", "SUSPENDED"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.newStatus").value("SUSPENDED"));
    }

    // ─── DELETE /api/v1/customers/{id} ──────────────────────────────────────

    @Test
    @DisplayName("DELETE /customers/1 — returns 200 on success")
    void delete_returns200() throws Exception {
        willDoNothing().given(customerService).delete(1L);

        mockMvc.perform(delete("/api/v1/customers/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("Customer deleted successfully"));
    }
}
