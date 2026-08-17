package com.penninebank.payments.repository;

import com.penninebank.payments.domain.PaymentInstruction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentInstructionRepository extends JpaRepository<PaymentInstruction, Long> {

    Optional<PaymentInstruction> findByIdempotencyKey(String idempotencyKey);

    Optional<PaymentInstruction> findByPaymentRef(String paymentRef);

    List<PaymentInstruction> findByCustomerRefOrderBySubmittedAtDesc(String customerRef);
}
