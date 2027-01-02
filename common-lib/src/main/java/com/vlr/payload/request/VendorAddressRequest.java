package com.vlr.payload.request;

import com.vlr.enums.AddressOwnerType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

import java.math.BigDecimal;


public record VendorAddressRequest(

        @NotBlank(message = "Vendor Id is required")
        @Size(max = 255)
        String vendorId,

        @NotNull(message = "Address owner type is required")
        AddressOwnerType ownerType,

        @NotBlank(message = "Address line 1 is required")
        @Size(max = 255)
        String addressLine1,

        @Size(max = 255)
        String addressLine2,

        @Size(max = 150)
        String landmark,

        @NotBlank(message = "City is required")
        @Size(max = 100)
        String city,

        @Size(max = 100)
        String district,

        @NotBlank(message = "State is required")
        @Size(max = 100)
        String state,

        @NotBlank(message = "Postal code is required")
        @Size(max = 15)
        String postalCode,

        @NotBlank(message = "Country is required")
        @Size(max = 100)
        String country,

        BigDecimal latitude,

        BigDecimal longitude,

        @Size(max = 100)
        String label
) {}