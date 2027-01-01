package com.vlr.payload.response;

import com.vlr.enums.UserRole;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record UserResponse(

        UUID id,

        String firstName,

        String lastName,

        String email,

        String mobile,

        List<UserRole> roles,

        LocalDateTime lastLogin,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}