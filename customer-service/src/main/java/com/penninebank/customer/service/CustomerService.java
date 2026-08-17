package com.penninebank.customer.service;

import com.penninebank.common.audit.AuditLogger;
import com.penninebank.customer.domain.Customer;
import com.penninebank.customer.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final AuditLogger auditLogger;

    public CustomerService(CustomerRepository customerRepository, AuditLogger auditLogger) {
        this.customerRepository = customerRepository;
        this.auditLogger = auditLogger;
    }

    public Customer create(Customer customer) {
        Customer saved = customerRepository.save(customer);
        auditLogger.record("system", "CUSTOMER_CREATED", saved.getCustomerRef(),
                "onboarded product journey");
        return saved;
    }

    public Optional<Customer> findByRef(String customerRef) {
        return customerRepository.findByCustomerRef(customerRef);
    }

    public Customer getById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No such customer: " + id));
    }

    public Customer update(Long id, Customer changes) {
        Customer existing = getById(id);
        existing.setEmail(changes.getEmail());
        existing.setPhone(changes.getPhone());
        Customer saved = customerRepository.save(existing);
        auditLogger.record(existing.getCustomerRef(), "CUSTOMER_UPDATED", existing.getCustomerRef(),
                "contact details amended");
        return saved;
    }

    public List<Customer> search(String lastName, java.time.LocalDate dob) {
        return customerRepository.findByLastNameAndDateOfBirth(lastName, dob);
    }
}
