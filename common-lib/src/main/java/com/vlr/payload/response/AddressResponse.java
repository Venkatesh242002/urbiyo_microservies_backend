package com.vlr.payload.response;

import java.time.LocalDateTime;

public record AddressResponse(
        Long id,
        String fullName,
        String mobile,
        String addressLine1,
        String addressLine2,
        String landmark,
        String city,
        String state,
        String postalCode,
        String country,
        String addressType,
        boolean defaultAddress,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}