package com.penninebank.payments.repository;

import com.penninebank.payments.domain.Payee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PayeeRepository extends JpaRepository<Payee, Long> {

    List<Payee> findByCustomerRef(String customerRef);

    Optional<Payee> findByIdAndCustomerRef(Long id, String customerRef);
}
