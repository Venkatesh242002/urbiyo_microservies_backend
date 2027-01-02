package com.vlr.payload.response;

import com.vlr.enums.BusinessVerificationStatus;
import com.vlr.enums.KycStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record StoreResponse(

        // Store identification
        String vendorId,

        // Authenticated account owner
        UUID ownerId,

        // Store information
        String name,
        String description,

        // Contact information
        String contactPersonName,
        String contactNumber,
        String email,

        // Store images
        String bannerImageUrl,
        String logoImageUrl,

        // Store statuses
        KycStatus kycStatus,
        BusinessVerificationStatus verificationStatus,
        boolean isActive,

        LocalDateTime createdAt,
        LocalDateTime updatedAt

) {}