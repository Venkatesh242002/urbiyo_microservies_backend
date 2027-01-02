package com.vlr.auth.validation;

import com.vlr.enums.UserRole;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

/**
 * Validates allowed role combinations.
 *
 * ADMIN must always be a standalone role.
 * CUSTOMER and SELLER_OWNER can be combined.
 */
public final class UserRoleValidator {

    private UserRoleValidator() {
        // Prevent creating instances of this utility class.
    }

    public static void validate(Set<UserRole> roles) {

        // Every account must have at least one role.
        if (roles == null || roles.isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one role is required"
            );
        }

        // ADMIN cannot be combined with customer or seller roles.
        if (roles.contains(UserRole.ADMIN) && roles.size() > 1) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "ADMIN cannot be combined with other roles"
            );
        }
    }
}