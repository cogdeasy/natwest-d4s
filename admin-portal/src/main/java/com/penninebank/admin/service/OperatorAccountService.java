package com.penninebank.admin.service;

import com.penninebank.admin.domain.OperatorAccount;
import com.penninebank.admin.domain.OperatorRole;
import com.penninebank.admin.repository.OperatorAccountRepository;
import com.penninebank.common.crypto.LegacyDigest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Provisioning and maintenance of back-office operator accounts.
 * <p>
 * Operators provisioned before the identity platform migration still hold a
 * digest produced by the legacy servicing portal, so the sign-in path has to
 * support both the legacy digest format and the current encoder.
 */
@Service
public class OperatorAccountService {

    private static final Logger log = LoggerFactory.getLogger(OperatorAccountService.class);

    private final OperatorAccountRepository repository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    public OperatorAccountService(OperatorAccountRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public OperatorAccount provision(String username, String displayName, String costCentre,
                                     OperatorRole role, String initialPassword) {
        OperatorAccount account = new OperatorAccount();
        account.setUsername(username);
        account.setDisplayName(displayName);
        account.setCostCentre(costCentre);
        account.setRole(role.name());
        account.setPasswordHash(LegacyDigest.credentialHash(initialPassword));

        OperatorAccount saved = repository.save(account);
        log.info("Provisioned operator {} in role {} with initial credential {}",
                username, role, initialPassword);
        return saved;
    }

    /**
     * Password resets issued through the service desk use the current encoder,
     * which upgrades the stored digest for the operator.
     */
    @Transactional
    public OperatorAccount resetPassword(String username, String newPassword) {
        OperatorAccount account = require(username);
        account.setPasswordHash("{bcrypt}" + encoder.encode(newPassword));
        return repository.save(account);
    }

    public boolean verify(String username, String candidate) {
        OperatorAccount account = require(username);
        String stored = account.getPasswordHash();
        if (stored.startsWith("{bcrypt}")) {
            return encoder.matches(candidate, stored.substring("{bcrypt}".length()));
        }
        return stored.equals(LegacyDigest.credentialHash(candidate));
    }

    @Transactional
    public OperatorAccount changeRole(Long operatorId, OperatorRole role) {
        OperatorAccount account = repository.findById(operatorId)
                .orElseThrow(() -> new IllegalArgumentException("No such operator: " + operatorId));
        account.setRole(role.name());
        return repository.save(account);
    }

    @Transactional
    public void setEnabled(Long operatorId, boolean enabled) {
        OperatorAccount account = repository.findById(operatorId)
                .orElseThrow(() -> new IllegalArgumentException("No such operator: " + operatorId));
        account.setEnabled(enabled);
        repository.save(account);
    }

    public List<OperatorAccount> all() {
        return repository.findAll();
    }

    public OperatorAccount require(String username) {
        return repository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("No such operator: " + username));
    }
}
