package com.vlr.payload.response;

import com.vlr.enums.AddressOwnerType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VendorAddressResponse(
        Long id,
        AddressOwnerType ownerType,
        String addressLine1,
        String addressLine2,
        String landmark,
        String city,
        String district,
        String state,
        String postalCode,
        String country,
        BigDecimal latitude,
        BigDecimal longitude,
        String label,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}