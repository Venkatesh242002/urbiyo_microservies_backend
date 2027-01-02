package com.vlr.payload.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StoreOnboardingRequest(

        @NotBlank(message = "Store name is required")
        @Size(max = 150)
        String name,

        @Size(max = 2000)
        String description,

        // Store contact person
        @Size(max = 100)
        String contactPersonName,

        @NotBlank(message = "Contact number is required")
        @Size(max = 20)
        String contactNumber,

        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email address")
        @Size(max = 254)
        String email,

        // Uploaded image URLs
        @Size(max = 2048)
        String bannerImageUrl,

        @Size(max = 2048)
        String logoImageUrl

) {}