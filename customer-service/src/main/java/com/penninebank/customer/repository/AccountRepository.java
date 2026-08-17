package com.penninebank.customer.repository;

import com.penninebank.customer.domain.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findByCustomerId(Long customerId);

    Optional<Account> findByIdAndCustomerId(Long id, Long customerId);
}
