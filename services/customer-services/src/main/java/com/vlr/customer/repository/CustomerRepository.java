package com.vlr.customer.repository;

import com.vlr.customer.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CustomerRepository
        extends JpaRepository<Customer, Long> {

    Optional<Customer> findByAuthUserId(UUID authUserId);

    boolean existsByAuthUserId(UUID authUserId);
}