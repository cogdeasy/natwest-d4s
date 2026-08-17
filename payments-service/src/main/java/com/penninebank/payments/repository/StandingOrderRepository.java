package com.penninebank.payments.repository;

import com.penninebank.payments.domain.StandingOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface StandingOrderRepository extends JpaRepository<StandingOrder, Long> {

    List<StandingOrder> findByCustomerRef(String customerRef);

    List<StandingOrder> findByActiveTrueAndNextRunDateLessThanEqual(LocalDate date);
}
