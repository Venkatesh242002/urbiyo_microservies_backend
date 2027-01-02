package com.vlr.config;

import lombok.RequiredArgsConstructor;

import org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.function.*;
import java.util.UUID;
import com.vlr.security.TokenBlacklistService;
@Configuration
@RequiredArgsConstructor
public class RouteConfig {

    private final JwtUtil jwtUtil;
    private final TokenBlacklistService tokenBlacklistService;

    // ------------------------------------------
    // 1. PUBLIC AUTH ROUTES
    // ------------------------------------------
    // No JWT required for registration and login.

    @Bean
    public RouterFunction<ServerResponse> authPublicRoutes() {

        return GatewayRouterFunctions.route("auth-public-routes")

                .route(
                        RequestPredicates.POST("/api/v1/auth/register"),
                        HandlerFunctions.http()
                )

                .route(
                        RequestPredicates.POST("/api/v1/auth/login"),
                        HandlerFunctions.http()
                )

                .route(
                        RequestPredicates.POST("/api/v1/auth/oauth/google"),
                        HandlerFunctions.http()
                )

                .route(
                        RequestPredicates.POST("/api/v1/auth/token/refresh"),
                        HandlerFunctions.http()
                )
                .route(
                        RequestPredicates.POST("/api/v1/auth/token/refresh"),
                        HandlerFunctions.http()
                )

                .route(
                        RequestPredicates.POST("/api/v1/auth/password/forgot"),
                        HandlerFunctions.http()
                )

                .route(
                        RequestPredicates.POST("/api/v1/auth/password/reset"),
                        HandlerFunctions.http()
                )

                .route(
                        RequestPredicates.path("/api/v1/auth/verification/**"),
                        HandlerFunctions.http()
                )
                // Vendor registration: no JWT required.
                .route(
                        RequestPredicates.POST("/api/v1/auth/vendor/register"),
                        HandlerFunctions.http()
                )

// Vendor login: no JWT required.
                .route(
                        RequestPredicates.POST("/api/v1/auth/vendor/login"),
                        HandlerFunctions.http()
                )
                .filter(
                        LoadBalancerFilterFunctions.lb("auth-service")
                )

                .build();
    }



    // ------------------------------------------
    // 2. PROTECTED AUTH ROUTES
    // ------------------------------------------
    // JWT required.

    @Bean
    public RouterFunction<ServerResponse> authProtectedRoutes() {

        return GatewayRouterFunctions.route("auth-protected-routes")

                .route(
                        RequestPredicates.path("/api/v1/auth/me/**"),
                        HandlerFunctions.http()
                )

                .route(
                        RequestPredicates.path("/api/v1/auth/sessions/**"),
                        HandlerFunctions.http()
                )

                .route(
                        RequestPredicates.POST("/api/v1/auth/logout"),
                        HandlerFunctions.http()
                )

                .route(
                        RequestPredicates.POST("/api/v1/auth/logout-all"),
                        HandlerFunctions.http()
                )

                .route(
                        RequestPredicates.PUT("/api/v1/auth/password"),
                        HandlerFunctions.http()
                )

                .before(this::jwtAuthFilter)

                .filter(
                        LoadBalancerFilterFunctions.lb("auth-service")
                )

                .build();
    }

    @Bean
    @Order(1)
    public RouterFunction<ServerResponse> becomeSellerRoutes() {

        return GatewayRouterFunctions.route("become-seller-route")

                .route(
                        RequestPredicates.POST(
                                "/api/v1/auth/become-seller"
                        ),
                        HandlerFunctions.http()
                ) .route(
                        RequestPredicates.POST(
                                "/api/v1/auth/vendor/registration"
                        ),
                        HandlerFunctions.http()
                )

                .filter(
                        LoadBalancerFilterFunctions.lb("auth-service")
                )

                // JWT authentication is mandatory
                .before(this::jwtAuthFilter)

                .build();
    }


    // ------------------------------------------
    // 3. CUSTOMER SERVICE ROUTES
    // ------------------------------------------
    // JWT required for customer operations.

    @Bean
    public RouterFunction<ServerResponse> customerServiceRoutes() {

        return GatewayRouterFunctions.route("customer-service-routes")

                .route(
                        RequestPredicates.path("/api/v1/customers/**"),
                        HandlerFunctions.http()
                )

                .before(this::jwtAuthFilter)

                .filter(
                        LoadBalancerFilterFunctions.lb("customer-services")
                )

                .build();
    }// ------------------------------------------
    // 4. address SERVICE ROUTES
    // ------------------------------------------
    // JWT required for customer operations.

    @Bean
    public RouterFunction<ServerResponse> addressServiceRoutes() {

        return GatewayRouterFunctions.route("address-service-routes")

                .route(
                        RequestPredicates.path("/api/v1/customer-addresses/**"),
                        HandlerFunctions.http()
                ) .route(
                        RequestPredicates.path("/api/v1/vendor-addresses/**"),
                        HandlerFunctions.http()
                )

                .before(this::jwtAuthFilter)

                .filter(
                        LoadBalancerFilterFunctions.lb("address-services")
                )

                .build();
    } // ------------------------------------------
    // 5.  Business service (Vendor SERVICE ROUTES)
    // ------------------------------------------
    // JWT required for customer operations.

    @Bean
    public RouterFunction<ServerResponse> businessServiceRoutes() {

        return GatewayRouterFunctions.route("business-service-routes")

                .route(
                        RequestPredicates.path(
                                "/api/v1/business/stores/**"
                        ),
                        HandlerFunctions.http()
                )

                .before(this::jwtAuthFilter)

                .filter(
                        LoadBalancerFilterFunctions.lb("business-services")
                )

                .build();
    }


    // ------------------------------------------
    // 4. JWT VALIDATION FILTER
    // ------------------------------------------

    private ServerRequest jwtAuthFilter(ServerRequest request) {

        String authHeader = request.headers()
                .firstHeader(JwtConstant.JWT_HEADER);

        if (authHeader == null ||
                !authHeader.startsWith(JwtConstant.TOKEN_PREFIX)) {

            throw unauthorized();
        }

        String token = authHeader.substring(
                JwtConstant.TOKEN_PREFIX.length()
        ).trim();

        if (token.isBlank() || !jwtUtil.isTokenValid(token)) {
            throw unauthorized();
        }
        // Step 4: Check whether JWT has been revoked
        if (tokenBlacklistService.isRevoked(token)) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "JWT token has been revoked. Please login again."
            );
        }

        try {

            String email = jwtUtil.extractEmail(token);
            String authorities = jwtUtil.extractAuthorities(token);
            UUID userId = jwtUtil.extractUserId(token);

            if (email == null ||
                    email.isBlank() ||
                    authorities == null ||
                    authorities.isBlank() ||
                    userId == null) {

                throw unauthorized();
            }

            // Forward trusted identity from the validated JWT.
            return ServerRequest.from(request)
                    .headers(headers -> {

                        // Remove any identity headers supplied by the client.
                        headers.remove("X-User-Id");
                        headers.remove("X-User-Email");
                        headers.remove("X-User-Roles");

                        headers.set(
                                "X-User-Id",
                                String.valueOf(userId)
                        );

                        headers.set(
                                "X-User-Email",
                                email
                        );

                        headers.set(
                                "X-User-Roles",
                                authorities
                        );

                    })
                    .build();

        } catch (ResponseStatusException exception) {

            throw exception;

        } catch (RuntimeException exception) {

            throw unauthorized();
        }
    }


    private ResponseStatusException unauthorized() {

        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Missing or invalid JWT token"
        );
    }

}