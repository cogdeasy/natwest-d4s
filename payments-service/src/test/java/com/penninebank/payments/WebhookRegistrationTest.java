package com.penninebank.payments;

import com.penninebank.payments.webhook.WebhookRegistrationService;
import com.penninebank.payments.webhook.WebhookSubscription;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class WebhookRegistrationTest {

    @Autowired
    private WebhookRegistrationService registrationService;

    @Test
    void acceptsCallbackOnRegisteredHost() {
        WebhookSubscription subscription = registrationService.register("CORP-4402",
                "https://corporate-callbacks.penninebank.internal/payments/status",
                "PAYMENT_STATUS");
        assertEquals("CORP-4402", subscription.getCorporateRef());
    }

    @Test
    void rejectsCallbackOnUnregisteredHost() {
        assertThrows(IllegalArgumentException.class, () -> registrationService.register("CORP-4402",
                "https://169.254.169.254/latest/meta-data/", "PAYMENT_STATUS"));
    }

    @Test
    void rejectsPlaintextCallback() {
        assertThrows(IllegalArgumentException.class, () -> registrationService.register("CORP-4402",
                "http://corporate-callbacks.penninebank.internal/payments/status",
                "PAYMENT_STATUS"));
    }
}
