package com.penninebank.payments.controller;

import com.penninebank.common.security.CurrentUser;
import com.penninebank.payments.webhook.WebhookRegistrationService;
import com.penninebank.payments.webhook.WebhookSubscription;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/webhooks")
@Tag(name = "Webhooks", description = "Corporate channel event callbacks")
public class WebhookController {

    private final WebhookRegistrationService registrationService;

    public WebhookController(WebhookRegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping
    @Operation(summary = "Register a payment status callback for a corporate channel")
    public ResponseEntity<WebhookSubscription> register(@AuthenticationPrincipal CurrentUser user,
                                                        @RequestParam String callbackUrl,
                                                        @RequestParam String eventType) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(registrationService.register(user.getSubject(), callbackUrl, eventType));
    }

    @GetMapping
    @Operation(summary = "List registered callbacks for the corporate channel")
    public List<WebhookSubscription> list(@AuthenticationPrincipal CurrentUser user) {
        return registrationService.list(user.getSubject());
    }
}
