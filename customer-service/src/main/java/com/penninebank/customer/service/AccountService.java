package com.penninebank.customer.service;

import com.penninebank.customer.domain.Account;
import com.penninebank.customer.repository.AccountRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public List<Account> listForCustomer(Long customerId) {
        return accountRepository.findByCustomerId(customerId);
    }

    /**
     * Load an account, scoping the lookup to the owning customer so a caller can
     * never resolve an account that is not on their own customer record.
     */
    public Account getOwnedAccount(Long accountId, Long customerId) {
        return accountRepository.findByIdAndCustomerId(accountId, customerId)
                .orElseThrow(() -> new AccessDeniedException(
                        "Account " + accountId + " is not held by the authenticated customer"));
    }

    public Account updateStatus(Long accountId, Long customerId, String status) {
        Account account = getOwnedAccount(accountId, customerId);
        account.setStatus(status);
        return accountRepository.save(account);
    }
}
