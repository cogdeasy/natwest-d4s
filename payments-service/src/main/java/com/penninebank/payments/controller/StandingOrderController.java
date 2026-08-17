package com.penninebank.payments.controller;

import com.penninebank.common.security.CurrentUser;
import com.penninebank.payments.domain.StandingOrder;
import com.penninebank.payments.service.PayeeService;
import com.penninebank.payments.service.StandingOrderService;
import com.penninebank.payments.web.StandingOrderRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/v1/standing-orders")
@Tag(name = "Standing Orders", description = "Recurring payment scheduling")
public class StandingOrderController {

    private final StandingOrderService standingOrderService;
    private final PayeeService payeeService;

    public StandingOrderController(StandingOrderService standingOrderService,
                                   PayeeService payeeService) {
        this.standingOrderService = standingOrderService;
        this.payeeService = payeeService;
    }

    @PostMapping
    @Operation(summary = "Schedule a standing order")
    public ResponseEntity<StandingOrder> create(@AuthenticationPrincipal CurrentUser user,
                                                @Valid @RequestBody StandingOrderRequest request) {
        // The payee must be one held by the authenticated customer.
        payeeService.getOwned(request.getPayeeId(), user.getSubject());

        StandingOrder order = new StandingOrder();
        order.setDebtorAccountId(request.getDebtorAccountId());
        order.setPayeeId(request.getPayeeId());
        order.setAmountMinor(request.getAmountMinor());
        order.setFrequency(request.getFrequency());
        order.setNextRunDate(request.getNextRunDate());
        order.setFinalRunDate(request.getFinalRunDate());
        order.setReference(request.getReference());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(standingOrderService.schedule(user.getSubject(), order));
    }

    @GetMapping
    @Operation(summary = "List the authenticated customer's standing orders")
    public List<StandingOrder> list(@AuthenticationPrincipal CurrentUser user) {
        return standingOrderService.list(user.getSubject());
    }
}
