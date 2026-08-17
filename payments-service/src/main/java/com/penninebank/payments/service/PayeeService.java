package com.penninebank.payments.service;

import com.penninebank.common.crypto.FieldCipher;
import com.penninebank.payments.domain.Payee;
import com.penninebank.payments.repository.PayeeRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PayeeService {

    private final PayeeRepository payeeRepository;

    public PayeeService(PayeeRepository payeeRepository) {
        this.payeeRepository = payeeRepository;
    }

    public Payee add(String customerRef, Payee payee) {
        payee.setCustomerRef(customerRef);
        payee.setProtectedReference(
                FieldCipher.protect(payee.getSortCode() + ":" + payee.getAccountNumber()));
        payee.setConfirmationOfPayeeStatus("MATCHED");
        return payeeRepository.save(payee);
    }

    public List<Payee> list(String customerRef) {
        return payeeRepository.findByCustomerRef(customerRef);
    }

    /**
     * Load a payee, scoped to the owning customer so payees cannot be resolved
     * across customer records.
     */
    public Payee getOwned(Long payeeId, String customerRef) {
        return payeeRepository.findByIdAndCustomerRef(payeeId, customerRef)
                .orElseThrow(() -> new AccessDeniedException(
                        "Payee " + payeeId + " is not held by the authenticated customer"));
    }
}
