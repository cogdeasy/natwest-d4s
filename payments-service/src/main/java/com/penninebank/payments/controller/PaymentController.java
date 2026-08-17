package com.penninebank.payments.controller;

import com.penninebank.common.security.CurrentUser;
import com.penninebank.payments.domain.PaymentInstruction;
import com.penninebank.payments.ingest.CreditTransfer;
import com.penninebank.payments.ingest.PaymentFileIngestService;
import com.penninebank.payments.service.PaymentService;
import com.penninebank.payments.web.PaymentRequest;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/v1/payments")
@Tag(name = "Payments", description = "Domestic payment initiation")
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentFileIngestService ingestService;

    public PaymentController(PaymentService paymentService, PaymentFileIngestService ingestService) {
        this.paymentService = paymentService;
        this.ingestService = ingestService;
    }

    @PostMapping
    @Operation(summary = "Submit a domestic payment instruction")
    public ResponseEntity<PaymentInstruction> submit(@AuthenticationPrincipal CurrentUser user,
                                                      @Valid @RequestBody PaymentRequest request) {
        PaymentInstruction instruction = new PaymentInstruction();
        instruction.setIdempotencyKey(request.getIdempotencyKey());
        instruction.setCustomerRef(user.getSubject());
        instruction.setDebtorAccountId(request.getDebtorAccountId());
        instruction.setCreditorSortCode(request.getCreditorSortCode());
        instruction.setCreditorAccountNumber(request.getCreditorAccountNumber());
        instruction.setAmountMinor(request.getAmountMinor());
        instruction.setCurrency(request.getCurrency());
        instruction.setReference(request.getReference());
        instruction.setScheme(request.getScheme());
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.submit(instruction));
    }

    @GetMapping("/history")
    @Operation(summary = "List the authenticated customer's payment history")
    public List<PaymentInstruction> history(@AuthenticationPrincipal CurrentUser user) {
        return paymentService.history(user.getSubject());
    }

    @GetMapping("/{paymentRef}")
    @Operation(summary = "Fetch a payment by reference")
    public PaymentInstruction byRef(@PathVariable String paymentRef) {
        return paymentService.byRef(paymentRef);
    }

    @PostMapping("/import")
    @Operation(summary = "Ingest a pain.001 bulk payment initiation file")
    public List<CreditTransfer> importFile(@AuthenticationPrincipal CurrentUser user,
                                           @RequestParam("file") MultipartFile file)
            throws IOException {
        return ingestService.ingest(user.getSubject(), file.getBytes());
    }
}
