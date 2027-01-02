package com.vlr.business.service.impl;

import com.vlr.business.mapper.StoreMapper;
import com.vlr.business.model.Store;
import com.vlr.business.repository.StoreRepository;
import com.vlr.business.service.StoreService;
import com.vlr.payload.request.StoreOnboardingRequest;
import com.vlr.payload.response.StoreResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class StoreServiceImpl implements StoreService {

    private final StoreRepository repository;
    private final StoreMapper mapper;

    public StoreServiceImpl(
            StoreRepository repository,
            StoreMapper mapper
    ) {
        this.repository = repository;
        this.mapper = mapper;
    }

    // =====================================================
    // ONBOARD STORE
    // =====================================================

    @Override
    @Transactional
    public StoreResponse onboardStore(
            UUID ownerId,
            StoreOnboardingRequest request
    ) {

        if (repository.existsByOwnerId(ownerId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A store is already registered for this account."
            );
        }

        Store store = mapper.toEntity(request, ownerId);

        Store savedStore = repository.save(store);

        return mapper.toResponse(savedStore);
    }

    // =====================================================
    // GET MY STORE
    // =====================================================

    @Override
    @Transactional(readOnly = true)
    public StoreResponse getMyStore(UUID ownerId) {

        Store store = findStoreByOwnerId(ownerId);

        return mapper.toResponse(store);
    }

    // =====================================================
    // UPDATE MY STORE
    // =====================================================

    @Override
    @Transactional
    public StoreResponse updateMyStore(
            UUID ownerId,
            StoreOnboardingRequest request
    ) {

        Store store = findStoreByOwnerId(ownerId);

        mapper.updateEntity(store, request);

        Store updatedStore = repository.save(store);

        return mapper.toResponse(updatedStore);
    }

    // =====================================================
    // PRIVATE METHOD
    // =====================================================

    private Store findStoreByOwnerId(UUID ownerId) {

        return repository.findByOwnerId(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Store not found for this account."
                ));
    }
}