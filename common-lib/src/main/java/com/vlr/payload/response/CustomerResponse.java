package com.vlr.payload.dto;

import com.vlr.enums.Gender;
import com.vlr.enums.KycStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public record CustomerResponse(
        Long id,
        UUID authUserId,
        String firstName,
        String lastName,
        String email,
        String mobile,
        Gender gender,
        LocalDate dateOfBirth,
        String profileImageUrl,
        KycStatus kycStatus,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}