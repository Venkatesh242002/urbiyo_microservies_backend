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

import com.vlr.payload.request.LoginRequest;
import com.vlr.payload.request.RegisterRequest;
import com.vlr.payload.request.VendorRegisterRequest;
import com.vlr.payload.response.AuthDataResponse;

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
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String USER_REGISTERED_TOPIC = "user.registered";

    private final UserRepository userRepository;
    private final AuthOutboxEventRepository outboxRepository;

    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;
    private final UserMapper userMapper;
    private final TokenBlacklistService tokenBlacklistService;


    // =========================================================
    // 1. CUSTOMER REGISTRATION
    // =========================================================

    @Override
    @Transactional
    public AuthDataResponse registration(RegisterRequest request) {

        /*
         * Customer registration always receives CUSTOMER role.
         *
         * We do not accept the role from the request body.
         */
        return registerAccount(
                request.getFirstName(),
                request.getLastName(),
                request.getEmail(),
                request.getMobile(),
                request.getPassword(),
                request.getConfirmPassword(),
                EnumSet.of(UserRole.CUSTOMER)
        );
    }


    // =========================================================
    // 2. VENDOR REGISTRATION
    // =========================================================

    @Override
    @Transactional
    public AuthDataResponse vendorRegistration(
            VendorRegisterRequest request
    ) {

        /*
         * Vendor accounts receive two roles:
         *
         * CUSTOMER:
         * The vendor can also use the customer application.
         *
         * SELLER_OWNER:
         * Allows access to seller/vendor functionality.
         *
         * Both roles are assigned by the backend.
         */
        return registerAccount(
                request.getFirstName(),
                request.getLastName(),
                request.getEmail(),
                request.getMobile(),
                request.getPassword(),
                request.getConfirmPassword(),
                EnumSet.of(
                        UserRole.CUSTOMER,
                        UserRole.SELLER_OWNER
                )
        );
    }


    // =========================================================
    // 3. SHARED REGISTRATION METHOD
    // =========================================================

    /**
     * Shared logic for customer and vendor registration.
     *
     * This method performs:
     * 1. Password confirmation validation.
     * 2. Email and mobile normalization.
     * 3. Duplicate email/mobile checks.
     * 4. BCrypt password encryption.
     * 5. User and role persistence.
     * 6. Kafka outbox event creation.
     * 7. JWT generation.
     *
     * The caller determines the roles. The client never does.
     */
    private AuthDataResponse registerAccount(
            String firstName,
            String lastName,
            String emailInput,
            String mobileInput,
            String password,
            String confirmPassword,
            EnumSet<UserRole> assignedRoles
    ) {

        // 1. Make sure both password fields match.
        if (password == null
                || !Objects.equals(password, confirmPassword)) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password and confirm password do not match"
            );
        }

        // 2. Normalize input to avoid duplicate accounts
        // caused by uppercase emails or surrounding whitespace.
        String normalizedEmail = emailInput
                .trim()
                .toLowerCase(Locale.ROOT);

        String normalizedMobile = mobileInput.trim();

        // 3. Check whether email is already registered.
        if (userRepository.existsByEmail(normalizedEmail)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        // 4. Check whether mobile number is already registered.
        if (userRepository.existsByMobile(normalizedMobile)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Mobile number is already registered"
            );
        }

        // 5. Validate the roles assigned by the backend.
        UserRoleValidator.validate(assignedRoles);

        // 6. Create the user entity.
        // Password is stored only as a BCrypt hash.
        User user = User.builder()
                .firstName(firstName.trim())
                .lastName(lastName.trim())
                .email(normalizedEmail)
                .mobile(normalizedMobile)
                .passwordHash(
                        passwordEncoder.encode(password)
                )
                .roles(EnumSet.copyOf(assignedRoles))
                .lastLogin(LocalDateTime.now())
                .build();

        // 7. Save the user and generate its UUID.
        User savedUser = userRepository.save(user);

        /*
         * 8. Create the registration event.
         *
         * The event is saved in the outbox table.
         * It is published to Kafka by your existing OutboxPublisher.
         *
         * This keeps event publishing separate from the registration
         * request and preserves your existing transactional design.
         */
        UserRegisteredEvent event = new UserRegisteredEvent(
                UUID.randomUUID().toString(),
                savedUser.getId(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getEmail(),
                savedUser.getMobile(),
                Instant.now()
        );

        AuthOutboxEvent outboxEvent = AuthOutboxEvent.from(
                event,
                USER_REGISTERED_TOPIC
        );

        outboxRepository.save(outboxEvent);

        // 9. Generate JWT and return the saved user profile.
        return createAuthResponse(savedUser);
    }


    // =========================================================
    // 4. GENERAL LOGIN
    // =========================================================

    @Override
    @Transactional
    public AuthDataResponse login(LoginRequest request) {

        /*
         * General login accepts any existing account
         * with valid email and password.
         *
         * This preserves your current login behaviour.
         */
        return authenticateUser(request, null);
    }


    // =========================================================
    // 5. VENDOR LOGIN
    // =========================================================

    @Override
    @Transactional
    public AuthDataResponse vendorLogin(LoginRequest request) {

        /*
         * Vendor login requires SELLER_OWNER role.
         *
         * A valid customer account without SELLER_OWNER
         * cannot use the vendor login endpoint.
         */
        return authenticateUser(
                request,
                UserRole.SELLER_OWNER
        );
    }


    // =========================================================
    // 6. SHARED AUTHENTICATION METHOD
    // =========================================================

    /**
     * Shared login logic.
     *
     * requiredRole:
     * null = normal login
     * SELLER_OWNER = vendor-only login
     *
     * Both endpoints use the same password verification,
     * last-login update and JWT generation.
     */
    private AuthDataResponse authenticateUser(
            LoginRequest request,
            UserRole requiredRole
    ) {

        // 1. Normalize the email address.
        String normalizedEmail = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        // 2. Find the account using email.
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"
                ));

        // 3. Verify the password against the BCrypt hash.
        if (!passwordEncoder.matches(
                request.password(),
                user.getPasswordHash()
        )) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        // 4. Check required role after successful authentication.
        if (requiredRole != null
                && (user.getRoles() == null
                || !user.getRoles().contains(requiredRole))) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This account does not have vendor access"
            );
        }

        // 5. Update the last login timestamp.
        user.setLastLogin(LocalDateTime.now());

        User savedUser = userRepository.save(user);

        // 6. Generate a JWT and return the user profile.
        return createAuthResponse(savedUser);
    }


    // =========================================================
    // 7. SHARED JWT AND AUTH RESPONSE CREATION
    // =========================================================

    /**
     * Generates JWT authorities directly from the roles
     * stored in the database.
     *
     * The response does not expose the password hash.
     */
    private AuthDataResponse createAuthResponse(User user) {

        // A valid account must have at least one role.
        if (user.getRoles() == null || user.getRoles().isEmpty()) {

            throw new IllegalStateException(
                    "User has no assigned roles. User ID: " + user.getId()
            );
        }

        // Convert database roles into Spring Security authorities.
        List<SimpleGrantedAuthority> authorities =
                user.getRoles()
                        .stream()
                        .map(role -> new SimpleGrantedAuthority(
                                "ROLE_" + role.name()
                        ))
                        .toList();

        // Create authenticated Spring Security principal.
        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        user.getEmail(),
                        null,
                        authorities
                );

        // Generate token containing user ID and role authorities.
        String jwt = jwtProvider.generateToken(
                authentication,
                user.getId()
        );

        // Map entity into safe response DTO.
        return new AuthDataResponse(
                jwt,
                userMapper.toResponse(user)
        );
    }


    // =========================================================
    // 8. EXISTING CUSTOMER -> SELLER CONVERSION
    // =========================================================

    @Override
    @Transactional
    public AuthDataResponse becomeSeller(UUID userId) {

        // 1. Find the currently authenticated user.
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        // 2. Start with CUSTOMER and preserve existing roles.
        EnumSet<UserRole> roles = EnumSet.of(UserRole.CUSTOMER);

        if (user.getRoles() != null) {
            roles.addAll(user.getRoles());
        }

        // 3. An administrator must never be converted into a seller.
        if (roles.contains(UserRole.ADMIN)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Admin accounts cannot become sellers"
            );
        }

        // 4. Add seller role without removing other roles.
        roles.add(UserRole.SELLER_OWNER);

        UserRoleValidator.validate(roles);

        // 5. Save updated roles.
        user.setRoles(roles);

        User savedUser = userRepository.save(user);

        // 6. Return a new JWT containing the updated roles.
        return createAuthResponse(savedUser);
    }


    // =========================================================
    // 9. LOGOUT
    // =========================================================

    @Override
    public void logout(String token) {

        try {

            // Validate JWT and obtain its expiry time.
            Instant expiration = jwtProvider.extractExpiration(token);

            // Revoke token in Redis until its original expiry.
            tokenBlacklistService.revoke(
                    token,
                    expiration
            );

        } catch (JwtException | IllegalArgumentException exception) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid or expired JWT token"
            );
        }
    }
}