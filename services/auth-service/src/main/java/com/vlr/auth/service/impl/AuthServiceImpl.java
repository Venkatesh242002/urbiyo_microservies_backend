package com.vlr.auth.service.impl;

import com.vlr.auth.config.JwtProvider;
import com.vlr.auth.model.AuthOutboxEvent;
import com.vlr.auth.model.User;
import com.vlr.auth.repository.AuthOutboxEventRepository;
import com.vlr.auth.repository.UserRepository;
import com.vlr.auth.service.AuthService;

import com.vlr.enums.UserRole;
import com.vlr.events.UserRegisteredEvent;
import com.vlr.payload.dto.UserDTO;
import com.vlr.payload.request.RegisterRequest;
import com.vlr.payload.response.AuthResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String USER_REGISTERED_TOPIC =
            "user.registered";

    private final UserRepository userRepository;
    private final AuthOutboxEventRepository outboxRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    @Override
    @Transactional
    public AuthResponse registration(RegisterRequest request) {

        // 1. Validate password confirmation
        if (!request.getPassword()
                .equals(request.getConfirmPassword())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password and confirm password do not match"
            );
        }

        // 2. Normalize email and mobile
        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        String mobile = request.getMobile().trim();

        // 3. Check duplicate email
        if (userRepository.existsByEmail(email)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        // 4. Check duplicate mobile
        if (userRepository.existsByMobile(mobile)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Mobile number is already registered"
            );
        }

        // 5. Create Auth User
        User user = User.builder()
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .email(email)
                .mobile(mobile)
                .passwordHash(
                        passwordEncoder.encode(request.getPassword())
                )
                .role(UserRole.CUSTOMER)
                .lastLogin(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);

        // 6. Create registration event
        UserRegisteredEvent event = new UserRegisteredEvent(
                UUID.randomUUID().toString(),
                savedUser.getId(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getEmail(),
                savedUser.getMobile(),
                Instant.now()
        );

        // 7. Save outbox event in the same DB transaction
        AuthOutboxEvent outboxEvent =
                AuthOutboxEvent.from(
                        event,
                        USER_REGISTERED_TOPIC
                );

        outboxRepository.save(outboxEvent);

        // 8. Generate JWT
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        savedUser.getEmail(),
                        null,
                        List.of(
                                new SimpleGrantedAuthority(
                                        "ROLE_" +
                                                savedUser.getRole().name()
                                )
                        )
                );

        String jwt = jwtProvider.generateToken(
                authentication,
                savedUser.getId()
        );

        // 9. Build response without password
        UserDTO userDTO = UserDTO.builder()
                .id(savedUser.getId())
                .firstName(savedUser.getFirstName())
                .lastName(savedUser.getLastName())
                .email(savedUser.getEmail())
                .mobile(savedUser.getMobile())
                .role(savedUser.getRole())
                .lastLogin(savedUser.getLastLogin())
                .build();

        return new AuthResponse(
                jwt,
                "Registration successful",
                "Welcome " + savedUser.getFirstName(),
                userDTO
        );
    }
}