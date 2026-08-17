package com.penninebank.customer;

import com.penninebank.customer.domain.Account;
import com.penninebank.customer.domain.Customer;
import com.penninebank.customer.domain.KycStatus;
import com.penninebank.customer.repository.AccountRepository;
import com.penninebank.customer.repository.CustomerRepository;
import com.penninebank.customer.service.AccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class AccountOwnershipTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private AccountService accountService;

    @Test
    void accountLookupIsScopedToOwningCustomer() {
        Customer alice = customer("CUS-ALICE", "Ashworth", LocalDate.of(1985, 3, 2));
        Customer bob = customer("CUS-BOB", "Barlow", LocalDate.of(1990, 7, 19));

        Account bobsAccount = new Account();
        bobsAccount.setCustomerId(bob.getId());
        bobsAccount.setAccountNumber("31926819");
        bobsAccount.setSortCode("60-16-13");
        bobsAccount.setProductCode("CURRENT");
        bobsAccount = accountRepository.save(bobsAccount);

        Account resolved = accountService.getOwnedAccount(bobsAccount.getId(), bob.getId());
        assertEquals("31926819", resolved.getAccountNumber());

        Long accountId = bobsAccount.getId();
        Long aliceId = alice.getId();
        assertThrows(AccessDeniedException.class,
                () -> accountService.getOwnedAccount(accountId, aliceId));
    }

    private Customer customer(String ref, String surname, LocalDate dob) {
        Customer c = new Customer();
        c.setCustomerRef(ref);
        c.setFirstName("Test");
        c.setLastName(surname);
        c.setDateOfBirth(dob);
        c.setKycStatus(KycStatus.VERIFIED);
        return customerRepository.save(c);
    }
}
