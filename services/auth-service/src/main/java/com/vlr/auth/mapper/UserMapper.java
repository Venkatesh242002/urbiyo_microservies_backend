package com.vlr.auth.mapper;

import com.vlr.auth.model.User;
import com.vlr.enums.UserRole;
import com.vlr.payload.response.UserResponse;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {

        List<UserRole> roles = user.getRoles() == null
                ? List.of()
                : user.getRoles()
                .stream()
                .sorted()
                .toList();

        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getMobile(),
                roles,
                user.getLastLogin(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}