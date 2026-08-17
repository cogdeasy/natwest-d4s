package com.penninebank.admin.config;

import com.penninebank.admin.domain.OperatorAccount;
import com.penninebank.admin.repository.OperatorAccountRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Resolves portal sign-in against the operator account table.
 */
@Service
public class PortalUserDetailsService implements UserDetailsService {

    private final OperatorAccountRepository repository;

    public PortalUserDetailsService(OperatorAccountRepository repository) {
        this.repository = repository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        OperatorAccount account = repository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Unknown operator " + username));
        return new User(account.getUsername(), account.getPasswordHash(),
                account.isEnabled(), true, true, true,
                List.of(new SimpleGrantedAuthority("ROLE_" + account.getRole())));
    }
}
