package com.tamara.interview.service;

import com.tamara.interview.exception.BusinessException;
import com.tamara.interview.exception.ResourceNotFoundException;
import com.tamara.interview.model.Customer;
import com.tamara.interview.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public Customer createCustomer(Customer customer) {
        log.info("Creating customer: {}", customer.getCustomerId());

        if (customerRepository.existsByCustomerId(customer.getCustomerId())) {
            throw new BusinessException(
                String.format("Customer with ID '%s' already exists", customer.getCustomerId()),
                "DUPLICATE_CUSTOMER_ID"
            );
        }

        if (customer.getEmail() != null && customerRepository.existsByEmail(customer.getEmail())) {
            throw new BusinessException(
                String.format("Customer with email '%s' already exists", customer.getEmail()),
                "DUPLICATE_EMAIL"
            );
        }

        if (customer.getIsActive() == null) {
            customer.setIsActive(true);
        }

        return customerRepository.save(customer);
    }

    public Customer findByCustomerId(String customerId) {
        return customerRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", customerId));
    }
}

