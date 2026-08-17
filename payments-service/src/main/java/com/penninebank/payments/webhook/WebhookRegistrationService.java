package com.penninebank.payments.webhook;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Registers the corporate channel callback endpoints that receive payment status
 * events. Callback destinations must resolve to a host that corporate onboarding
 * has registered for the channel, so the destination is checked against the
 * configured allowlist before the subscription is accepted.
 */
@Service
public class WebhookRegistrationService {

    private static final Logger log = LoggerFactory.getLogger(WebhookRegistrationService.class);

    private final WebhookSubscriptionRepository repository;
    private final List<String> allowedHosts;

    public WebhookRegistrationService(WebhookSubscriptionRepository repository,
                                      @Value("${payments.webhooks.allowed-hosts:}") String allowedHosts) {
        this.repository = repository;
        this.allowedHosts = Arrays.stream(allowedHosts.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    public WebhookSubscription register(String corporateRef, String callbackUrl, String eventType) {
        URI uri = URI.create(callbackUrl);
        if (!"https".equalsIgnoreCase(uri.getScheme())) {
            throw new IllegalArgumentException("Callback destination must use HTTPS");
        }
        if (uri.getHost() == null || !allowedHosts.contains(uri.getHost().toLowerCase())) {
            throw new IllegalArgumentException(
                    "Callback host is not registered for this corporate channel");
        }

        WebhookSubscription subscription = new WebhookSubscription();
        subscription.setCorporateRef(corporateRef);
        subscription.setCallbackUrl(callbackUrl);
        subscription.setEventType(eventType);
        WebhookSubscription saved = repository.save(subscription);
        log.info("Registered {} callback for corporate {}", eventType, corporateRef);
        return saved;
    }

    public List<WebhookSubscription> list(String corporateRef) {
        return repository.findByCorporateRefAndActiveTrue(corporateRef);
    }
}
