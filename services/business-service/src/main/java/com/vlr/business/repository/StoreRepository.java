package com.vlr.business.repository;

import com.vlr.business.model.Store;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface StoreRepository extends JpaRepository<Store, Long> {

    Optional<Store> findByOwnerId(UUID ownerId);

    boolean existsByOwnerId(UUID ownerId);
}