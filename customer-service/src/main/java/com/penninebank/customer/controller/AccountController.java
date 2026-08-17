package com.penninebank.customer.controller;

import com.penninebank.common.security.CurrentUser;
import com.penninebank.customer.domain.Account;
import com.penninebank.customer.domain.Customer;
import com.penninebank.customer.service.AccountService;
import com.penninebank.customer.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@Tag(name = "Accounts", description = "Account profile servicing")
public class AccountController {

    private final AccountService accountService;
    private final CustomerService customerService;

    public AccountController(AccountService accountService, CustomerService customerService) {
        this.accountService = accountService;
        this.customerService = customerService;
    }

    @GetMapping
    @Operation(summary = "List the authenticated customer's accounts")
    public List<Account> myAccounts(@AuthenticationPrincipal CurrentUser user) {
        Customer customer = resolve(user);
        return accountService.listForCustomer(customer.getId());
    }

    @GetMapping("/{accountId}")
    @Operation(summary = "Fetch a single account held by the authenticated customer")
    public ResponseEntity<Account> account(@AuthenticationPrincipal CurrentUser user,
                                           @PathVariable Long accountId) {
        Customer customer = resolve(user);
        return ResponseEntity.ok(accountService.getOwnedAccount(accountId, customer.getId()));
    }

    private Customer resolve(CurrentUser user) {
        return customerService.findByRef(user.getSubject())
                .orElseThrow(() -> new IllegalStateException("No customer for subject"));
    }
}
