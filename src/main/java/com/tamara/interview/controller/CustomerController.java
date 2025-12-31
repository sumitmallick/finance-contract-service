package com.tamara.interview.controller;

import com.tamara.interview.dto.ApiResponse;
import com.tamara.interview.model.Customer;
import com.tamara.interview.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@Tag(name = "Customer Management", description = "API for managing customers")
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    @Operation(summary = "Create a new customer", description = "Creates a new customer record")
    public ResponseEntity<ApiResponse<Customer>> createCustomer(@Valid @RequestBody Customer customer) {
        log.info("POST /api/v1/customers - Creating customer: {}", customer.getCustomerId());
        Customer created = customerService.createCustomer(customer);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Customer created successfully", created));
    }

    @GetMapping("/{customerId}")
    @Operation(summary = "Get customer by ID", description = "Retrieves a customer by their customer ID")
    public ResponseEntity<ApiResponse<Customer>> getCustomer(@PathVariable String customerId) {
        log.info("GET /api/v1/customers/{}", customerId);
        Customer customer = customerService.findByCustomerId(customerId);
        return ResponseEntity.ok(ApiResponse.success(customer));
    }
}

