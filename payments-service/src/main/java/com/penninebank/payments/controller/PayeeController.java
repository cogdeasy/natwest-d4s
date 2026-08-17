package com.penninebank.payments.controller;

import com.penninebank.common.security.CurrentUser;
import com.penninebank.payments.domain.Payee;
import com.penninebank.payments.service.PayeeService;
import com.penninebank.payments.web.PayeeRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/payees")
@Tag(name = "Payees", description = "Payee management")
public class PayeeController {

    private final PayeeService payeeService;

    public PayeeController(PayeeService payeeService) {
        this.payeeService = payeeService;
    }

    @PostMapping
    @Operation(summary = "Add a payee for the authenticated customer")
    public ResponseEntity<Payee> add(@AuthenticationPrincipal CurrentUser user,
                                     @Valid @RequestBody PayeeRequest request) {
        Payee payee = new Payee();
        payee.setDisplayName(request.getDisplayName());
        payee.setSortCode(request.getSortCode());
        payee.setAccountNumber(request.getAccountNumber());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(payeeService.add(user.getSubject(), payee));
    }

    @GetMapping
    @Operation(summary = "List the authenticated customer's payees")
    public List<Payee> list(@AuthenticationPrincipal CurrentUser user) {
        return payeeService.list(user.getSubject());
    }

    @GetMapping("/{payeeId}")
    @Operation(summary = "Fetch a payee held by the authenticated customer")
    public Payee get(@AuthenticationPrincipal CurrentUser user, @PathVariable Long payeeId) {
        return payeeService.getOwned(payeeId, user.getSubject());
    }
}
