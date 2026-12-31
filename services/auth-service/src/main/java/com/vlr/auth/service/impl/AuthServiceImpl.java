package com.vlr.auth.service.impl;

import com.vlr.auth.config.JwtProvider;
import com.vlr.auth.mapper.UserMapper;
import com.vlr.auth.model.AuthOutboxEvent;
import com.vlr.auth.model.User;
import com.vlr.auth.repository.AuthOutboxEventRepository;
import com.vlr.auth.repository.UserRepository;
import com.vlr.auth.security.TokenBlacklistService;
import com.vlr.auth.service.AuthService;

import com.vlr.auth.validation.UserRoleValidator;
import com.vlr.enums.UserRole;
import com.vlr.events.UserRegisteredEvent;
import com.vlr.payload.dto.UserDTO;
import com.vlr.payload.dto.UserResponse;
import com.vlr.payload.request.LoginRequest;
import com.vlr.payload.request.RegisterRequest;
import com.vlr.payload.response.AuthResponse;

import io.jsonwebtoken.JwtException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import com.vlr.auth.mapper.UserMapper;
import com.vlr.payload.response.AuthDataResponse;
import com.vlr.auth.validation.UserRoleValidator;
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserMapper userMapper;
    private final TokenBlacklistService tokenBlacklistService;


    private static final String USER_REGISTERED_TOPIC =
            "user.registered";

    private final UserRepository userRepository;
    private final AuthOutboxEventRepository outboxRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    @Override
    @Transactional
    public AuthDataResponse registration(RegisterRequest request) {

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
                .roles(resolveRegistrationRoles(request.getRole()))
                .lastLogin(LocalDateTime.now())
                .build();

        // ADD VALIDATION HERE
        UserRoleValidator.validate(user.getRoles());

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
        List<SimpleGrantedAuthority> authorities =
                savedUser.getRoles()
                        .stream()
                        .map(role -> new SimpleGrantedAuthority(
                                "ROLE_" + role.name()
                        ))
                        .toList();

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        savedUser.getEmail(),
                        null,
                        authorities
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
                .roles(savedUser.getRoles())
                .lastLogin(savedUser.getLastLogin())
                .build();

        // Map database entity to safe response DTO
        UserResponse userResponse = userMapper.toResponse(savedUser);

// Combine JWT and user response
        return new AuthDataResponse(
                jwt,
                userResponse
        );
    }

    @Override
    @Transactional
    public AuthDataResponse login(LoginRequest request) {

        // 1. Normalize email
        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // 2. Find user
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"
                ));

        // 3. Verify password
        if (!passwordEncoder.matches(
                request.password(),
                user.getPasswordHash()
        )) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        // 4. Update last login
        user.setLastLogin(LocalDateTime.now());
        User savedUser = userRepository.save(user);

        // 5. Create authorities from database roles
        List<SimpleGrantedAuthority> authorities =
                savedUser.getRoles()
                        .stream()
                        .map(role -> new SimpleGrantedAuthority(
                                "ROLE_" + role.name()
                        ))
                        .toList();

        // 6. Create authentication object
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        savedUser.getEmail(),
                        null,
                        authorities
                );

        // 7. Generate JWT
        String jwt = jwtProvider.generateToken(
                authentication,
                savedUser.getId()
        );

        // 8. Return JWT and user profile
        UserResponse userResponse =
                userMapper.toResponse(savedUser);

        return new AuthDataResponse(
                jwt,
                userResponse
        );
    }

    @Override
    @Transactional
    public AuthDataResponse becomeSeller(UUID userId) {

        // 1. Find authenticated user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        // 2. Admin cannot become a seller
        if (user.getRoles().contains(UserRole.ADMIN)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Admin accounts cannot become sellers"
            );
        }

        // 3. Preserve existing roles and add seller role
        EnumSet<UserRole> roles =
                EnumSet.of(UserRole.CUSTOMER);

        if (user.getRoles() != null) {
            roles.addAll(user.getRoles());
        }

        roles.add(UserRole.SELLER_OWNER);

        // 4. Validate role combination
        UserRoleValidator.validate(roles);

        // 5. Save updated roles
        user.setRoles(roles);

        User savedUser = userRepository.save(user);

        // 6. Generate updated JWT authorities
        List<SimpleGrantedAuthority> authorities =
                savedUser.getRoles()
                        .stream()
                        .map(role -> new SimpleGrantedAuthority(
                                "ROLE_" + role.name()
                        ))
                        .toList();

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        savedUser.getEmail(),
                        null,
                        authorities
                );

        // 7. Generate a new JWT containing seller role
        String jwt = jwtProvider.generateToken(
                authentication,
                savedUser.getId()
        );

        // 8. Return updated profile and JWT
        return new AuthDataResponse(
                jwt,
                userMapper.toResponse(savedUser)
        );
    }

    @Override
    public void logout(String token) {

        try {

            // Validate JWT signature and expiration
            Instant expiration = jwtProvider.extractExpiration(token);

            // Add token to Redis blacklist
            tokenBlacklistService.revoke(
                    token,
                    expiration
            );

        } catch (JwtException | IllegalArgumentException ex) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid or expired JWT token"
            );
        }
    }

    private EnumSet<UserRole> resolveRegistrationRoles(
            UserRole requestedRole
    ) {

        if (requestedRole == null) {
            requestedRole = UserRole.CUSTOMER;
        }

        // ADMIN cannot register through public registration.
        if (requestedRole == UserRole.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Admin registration is not allowed"
            );
        }

        EnumSet<UserRole> roles =
                EnumSet.of(UserRole.CUSTOMER);

        if (requestedRole == UserRole.SELLER_OWNER) {
            roles.add(UserRole.SELLER_OWNER);
        }

        UserRoleValidator.validate(roles);

        return roles;
    }
}