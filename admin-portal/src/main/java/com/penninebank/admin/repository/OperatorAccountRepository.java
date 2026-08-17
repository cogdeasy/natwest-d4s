package com.penninebank.admin.repository;

import com.penninebank.admin.domain.OperatorAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OperatorAccountRepository extends JpaRepository<OperatorAccount, Long> {

    Optional<OperatorAccount> findByUsername(String username);

    List<OperatorAccount> findByRoleOrderByUsername(String role);
}
