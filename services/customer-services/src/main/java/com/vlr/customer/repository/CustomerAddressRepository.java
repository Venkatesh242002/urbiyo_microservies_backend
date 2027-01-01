package com.vlr.customer.repository;

import com.vlr.customer.model.CustomerAddress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerAddressRepository
        extends JpaRepository<CustomerAddress, Long> {

    List<CustomerAddress> findAllByCustomerIdOrderByDefaultAddressDescIdDesc(
            Long customerId
    );

    Optional<CustomerAddress> findByIdAndCustomerId(
            Long id,
            Long customerId
    );

    Optional<CustomerAddress> findByCustomerIdAndDefaultAddressTrue(
            Long customerId
    );

    boolean existsByCustomerId(Long customerId);
}