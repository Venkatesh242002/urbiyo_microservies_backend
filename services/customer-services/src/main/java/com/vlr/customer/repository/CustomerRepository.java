package com.vlr.customer.repository;

import com.vlr.customer.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CustomerRepository
        extends JpaRepository<Customer, Long> {

    Optional<Customer> findByAuthUserId(Long authUserId);

    boolean existsByAuthUserId(Long authUserId);
}