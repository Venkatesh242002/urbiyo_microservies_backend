package com.vlr.address.repository;

import com.vlr.address.model.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {

    // Customer: get all addresses using ownerId
    List<Address> findAllByOwnerIdOrderByDefaultAddressDescCreatedAtDesc(
            String ownerId
    );

    // Customer: get one address using addressId and ownerId
    Optional<Address> findByIdAndOwnerId(
            Long id,
            String ownerId
    );

    // Vendor: get business address using ownerId
    Optional<Address> findByOwnerId(
            String ownerId
    );

    // Vendor: check whether an address already exists
    boolean existsByOwnerId(
            String ownerId
    );
}