package com.vlr.payload.response;

import com.vlr.enums.Gender;
import com.vlr.enums.KycStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Builder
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