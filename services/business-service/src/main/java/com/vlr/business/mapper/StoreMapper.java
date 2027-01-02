package com.vlr.business.mapper;

import com.vlr.business.model.Store;
import com.vlr.payload.request.StoreOnboardingRequest;
import com.vlr.payload.request.VendorAddressRequest;
import com.vlr.payload.response.StoreResponse;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class StoreMapper {

    public Store toEntity(
            StoreOnboardingRequest request,
            UUID ownerId
    ) {
        Store store = new Store();

        store.setOwnerId(ownerId);

        store.setName(request.name());
        store.setDescription(request.description());

        store.setContactPersonName(request.contactPersonName());
        store.setContactNumber(request.contactNumber());
        store.setEmail(request.email());

        store.setBannerImageUrl(request.bannerImageUrl());
        store.setLogoImageUrl(request.logoImageUrl());

        // Statuses are initialized by the entity.
        return store;
    }

    public void updateEntity(
            Store store,
            StoreOnboardingRequest request
    ) {
        if (request.name() != null) {
            store.setName(request.name());
        }

        if (request.description() != null) {
            store.setDescription(request.description());
        }

        if (request.contactPersonName() != null) {
            store.setContactPersonName(request.contactPersonName());
        }

        if (request.contactNumber() != null) {
            store.setContactNumber(request.contactNumber());
        }

        if (request.email() != null) {
            store.setEmail(request.email());
        }

        if (request.bannerImageUrl() != null) {
            store.setBannerImageUrl(request.bannerImageUrl());
        }

        if (request.logoImageUrl() != null) {
            store.setLogoImageUrl(request.logoImageUrl());
        }
    }

    public StoreResponse toResponse(Store store) {

        return new StoreResponse(
                String.valueOf(store.getId()),
                store.getOwnerId(),
                store.getName(),
                store.getDescription(),
                store.getContactPersonName(),
                store.getContactNumber(),
                store.getEmail(),
                store.getBannerImageUrl(),
                store.getLogoImageUrl(),
                store.getKycStatus(),
                store.getVerificationStatus(),
                store.isActive(),
                store.getCreatedAt(),
                store.getUpdatedAt()
        );
    }
}