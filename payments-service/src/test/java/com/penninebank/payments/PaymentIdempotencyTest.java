package com.penninebank.payments;

import com.penninebank.payments.domain.PaymentInstruction;
import com.penninebank.payments.service.PaymentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest
class PaymentIdempotencyTest {

    @Autowired
    private PaymentService paymentService;

    @Test
    void resubmittingTheSameIdempotencyKeyReturnsTheOriginalInstruction() {
        PaymentInstruction first = paymentService.submit(instruction("IDEM-0001"));
        assertNotNull(first.getPaymentRef());

        PaymentInstruction second = paymentService.submit(instruction("IDEM-0001"));
        assertEquals(first.getId(), second.getId());
        assertEquals(first.getPaymentRef(), second.getPaymentRef());
    }

    @Test
    void distinctIdempotencyKeysCreateDistinctInstructions() {
        PaymentInstruction first = paymentService.submit(instruction("IDEM-0002"));
        PaymentInstruction second = paymentService.submit(instruction("IDEM-0003"));
        assertEquals(false, first.getPaymentRef().equals(second.getPaymentRef()));
    }

    private PaymentInstruction instruction(String idempotencyKey) {
        PaymentInstruction instruction = new PaymentInstruction();
        instruction.setIdempotencyKey(idempotencyKey);
        instruction.setCustomerRef("CUS-100001");
        instruction.setDebtorAccountId(4001L);
        instruction.setCreditorSortCode("601613");
        instruction.setCreditorAccountNumber("31926819");
        instruction.setAmountMinor(125_00L);
        instruction.setCurrency("GBP");
        instruction.setReference("INVOICE 8891");
        instruction.setScheme("FPS");
        return instruction;
    }
}
