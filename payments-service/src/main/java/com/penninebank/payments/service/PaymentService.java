package com.penninebank.payments.service;

import com.penninebank.common.audit.AuditLogger;
import com.penninebank.payments.domain.PaymentInstruction;
import com.penninebank.payments.domain.PaymentStatus;
import com.penninebank.payments.repository.PaymentInstructionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentInstructionRepository repository;
    private final AuditLogger auditLogger;

    public PaymentService(PaymentInstructionRepository repository, AuditLogger auditLogger) {
        this.repository = repository;
        this.auditLogger = auditLogger;
    }

    @Transactional
    public PaymentInstruction submit(PaymentInstruction instruction) {
        return repository.findByIdempotencyKey(instruction.getIdempotencyKey())
                .orElseGet(() -> accept(instruction));
    }

    private PaymentInstruction accept(PaymentInstruction instruction) {
        instruction.setPaymentRef("PMT-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());
        instruction.setStatus(PaymentStatus.ACCEPTED);
        PaymentInstruction saved = repository.save(instruction);

        auditLogger.recordPaymentInstruction(
                saved.getCustomerRef(),
                "GB00PENN" + saved.getDebtorAccountId(),
                saved.getCreditorSortCode() + saved.getCreditorAccountNumber(),
                saved.getReference(),
                String.valueOf(saved.getAmountMinor()));
        return saved;
    }

    public List<PaymentInstruction> history(String customerRef) {
        return repository.findByCustomerRefOrderBySubmittedAtDesc(customerRef);
    }

    public PaymentInstruction byRef(String paymentRef) {
        return repository.findByPaymentRef(paymentRef)
                .orElseThrow(() -> new IllegalArgumentException("No such payment: " + paymentRef));
    }
}
