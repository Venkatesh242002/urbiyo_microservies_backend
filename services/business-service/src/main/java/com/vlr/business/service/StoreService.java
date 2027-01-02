package com.vlr.business.service;

import com.vlr.payload.request.StoreOnboardingRequest;
import com.vlr.payload.response.StoreResponse;

import java.util.UUID;

public interface StoreService {

    StoreResponse onboardStore(
            UUID ownerId,
            StoreOnboardingRequest request
    );

    StoreResponse getMyStore(UUID ownerId);

    StoreResponse updateMyStore(
            UUID ownerId,
            StoreOnboardingRequest request
    );
}