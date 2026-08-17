package com.penninebank.customer.repository;

import com.penninebank.customer.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByCustomerRef(String customerRef);

    @Query("select c from Customer c where lower(c.lastName) = lower(:lastName) "
            + "and c.dateOfBirth = :dateOfBirth")
    List<Customer> findByLastNameAndDateOfBirth(@Param("lastName") String lastName,
                                                @Param("dateOfBirth") java.time.LocalDate dateOfBirth);

    @Query(value = "select * from customer where email = :email", nativeQuery = true)
    Optional<Customer> findByEmailAddress(@Param("email") String email);
}
