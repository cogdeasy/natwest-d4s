package com.penninebank.admin;

import com.penninebank.admin.domain.OperatorAccount;
import com.penninebank.admin.domain.OperatorRole;
import com.penninebank.admin.service.OperatorAccountService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class OperatorAccountServiceTest {

    @Autowired
    private OperatorAccountService operatorAccountService;

    @Test
    void provisionedOperatorCanBeVerifiedAndUpgradedOnReset() {
        operatorAccountService.provision("agent.hthompson", "H Thompson", "CC-4420",
                OperatorRole.SERVICING_AGENT, "Autumn-Onboard-01");

        assertTrue(operatorAccountService.verify("agent.hthompson", "Autumn-Onboard-01"));
        assertFalse(operatorAccountService.verify("agent.hthompson", "Autumn-Onboard-02"));

        operatorAccountService.resetPassword("agent.hthompson", "Winter-Reset-77");
        OperatorAccount reloaded = operatorAccountService.require("agent.hthompson");
        assertTrue(reloaded.getPasswordHash().startsWith("{bcrypt}"));
        assertTrue(operatorAccountService.verify("agent.hthompson", "Winter-Reset-77"));
    }

    @Test
    void roleChangeIsPersisted() {
        OperatorAccount account = operatorAccountService.provision("agent.rpatel", "R Patel",
                "CC-4420", OperatorRole.SERVICING_AGENT, "Autumn-Onboard-02");

        operatorAccountService.changeRole(account.getId(), OperatorRole.FINCRIME_ANALYST);
        assertEquals(OperatorRole.FINCRIME_ANALYST.name(),
                operatorAccountService.require("agent.rpatel").getRole());
    }
}
