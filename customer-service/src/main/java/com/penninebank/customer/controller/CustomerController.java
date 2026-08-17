package com.penninebank.customer.controller;

import com.penninebank.customer.domain.Customer;
import com.penninebank.customer.service.CustomerService;
import com.penninebank.customer.web.CustomerRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
@Tag(name = "Customers", description = "Customer profile servicing")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    @Operation(summary = "Create a customer record")
    @PreAuthorize("hasRole('ONBOARDING')")
    public ResponseEntity<Customer> create(@Valid @RequestBody CustomerRequest request) {
        Customer customer = new Customer();
        customer.setCustomerRef("CUS-" + System.currentTimeMillis());
        customer.setFirstName(request.getFirstName());
        customer.setLastName(request.getLastName());
        customer.setDateOfBirth(request.getDateOfBirth());
        customer.setEmail(request.getEmail());
        customer.setPhone(request.getPhone());
        customer.setNationalInsuranceNo(request.getNationalInsuranceNo());
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.create(customer));
    }

    @GetMapping("/{customerRef}")
    @Operation(summary = "Fetch a customer by reference")
    public ResponseEntity<Customer> byRef(@PathVariable String customerRef) {
        return customerService.findByRef(customerRef)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Amend customer contact details")
    public ResponseEntity<Customer> update(@PathVariable Long id,
                                           @Valid @RequestBody CustomerRequest request) {
        Customer changes = new Customer();
        changes.setEmail(request.getEmail());
        changes.setPhone(request.getPhone());
        return ResponseEntity.ok(customerService.update(id, changes));
    }

    @GetMapping("/search")
    @Operation(summary = "Search customers by surname and date of birth")
    @PreAuthorize("hasAnyRole('ONBOARDING','SERVICING')")
    public List<Customer> search(@RequestParam String lastName,
                                 @RequestParam LocalDate dateOfBirth) {
        return customerService.search(lastName, dateOfBirth);
    }
}
