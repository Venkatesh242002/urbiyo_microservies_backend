package com.vlr.auth.validation;

import com.vlr.enums.UserRole;

import java.util.Set;

public final class UserRoleValidator {

    private UserRoleValidator() {
        // Utility class
    }

    public static void validate(Set<UserRole> roles) {

        if (roles == null || roles.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one role is required"
            );
        }

        if (roles.contains(UserRole.ADMIN) && roles.size() > 1) {
            throw new IllegalArgumentException(
                    "ADMIN cannot be combined with other roles"
            );
        }
    }
}