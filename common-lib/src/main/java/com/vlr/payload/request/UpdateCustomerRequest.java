package com.vlr.payload.request;

import com.vlr.enums.Gender;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateCustomerRequest(

        @Size(max = 100)
        String firstName,

        @Size(max = 100)
        String lastName,

        Gender gender,

        LocalDate dateOfBirth,

        @Size(max = 1000)
        String profileImageUrl
) {}