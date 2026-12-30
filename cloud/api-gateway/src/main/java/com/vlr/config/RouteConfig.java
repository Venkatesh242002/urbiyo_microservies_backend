package com.vlr.config;

import com.vlr.enums.UserRole;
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

@Configuration
@RequiredArgsConstructor
public class RouteConfig {
    private final JwtUtil jwtUtil;

    //    auth/register , auth/login
    @Bean
    public RouterFunction<ServerResponse> authRoutes() {
        return GatewayRouterFunctions.route("auth-routes")
                .route(RequestPredicates.path("/auth/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("auth-service"))
                .build();
    }

//    @Bean
//    public RouterFunction<ServerResponse> adminLocationServiceRoutes() {
//        return GatewayRouterFunctions.route("admin-location-routes")
//                .route(RequestPredicates.POST("/api/cities/**"), HandlerFunctions.http())
//                .route(RequestPredicates.POST("/api/airports/**"), HandlerFunctions.http())
//                .filter(LoadBalancerFilterFunctions.lb("location-service"))
//                .before(this::jwtAuthFilter)
//                .before(request -> requireRole(request, UserRole.ROLE_SYSTEM_ADMIN.toString()))
//                .build();
//    }
//
//    @Bean
//    @Order(1)
//    public RouterFunction<ServerResponse> adminAirlineCoreServiceRoutes() {
//        return GatewayRouterFunctions.route("admin-airline-core-routes")
//                .route(RequestPredicates.GET("/api/airlines/**"), HandlerFunctions.http())
//                .filter(LoadBalancerFilterFunctions.lb("airline-core-service"))
//                .before(this::jwtAuthFilter)
//                .before(request -> requireRole(request, UserRole.ROLE_SYSTEM_ADMIN.toString()))
//                .build();
//    }
//
//    @Bean
//    public RouterFunction<ServerResponse> userServiceRoutes() {
//        return GatewayRouterFunctions.route("user-service-routes")
//                .route(RequestPredicates.path("/api/users/**"), HandlerFunctions.http())
//                .filter(LoadBalancerFilterFunctions.lb("user-service"))
//                .before(this::jwtAuthFilter)
//                .build();
//    }
//
//    @Bean
//    @Order(2)
//    public RouterFunction<ServerResponse> airlineCoreServiceRoutes() {
//        return GatewayRouterFunctions.route("airline-core-routes")
//                // Create airline
//                .route(RequestPredicates.POST("/api/airlines"), HandlerFunctions.http())
//                .route(RequestPredicates.GET("/api/airlines/**"), HandlerFunctions.http())
//                .route(RequestPredicates.GET("/api/aircrafs/**"), HandlerFunctions.http())
//                .filter(LoadBalancerFilterFunctions.lb("airline-core-service"))
//                .before(this::jwtAuthFilter)
//                .build();
//    }
//
//    @Bean
//    public RouterFunction<ServerResponse> seatServiceRoutes() {
//
//        return GatewayRouterFunctions.route("seat-service-routes")
//
//                .route(
//                        RequestPredicates.path("/api/cabin-classes/**"),
//                        HandlerFunctions.http()
//                )
//
//                .route(
//                        RequestPredicates.path("/api/seat-map"),
//                        HandlerFunctions.http()
//                )
//
//                .route(
//                        RequestPredicates.path("/api/seat-map/**"),
//                        HandlerFunctions.http()
//                )
//
//                .route(
//                        RequestPredicates.path("/api/seats/**"),
//                        HandlerFunctions.http()
//                )
//
//                .route(
//                        RequestPredicates.path("/api/seat-instances/**"),
//                        HandlerFunctions.http()
//                )
//
//                .route(
//                        RequestPredicates.path("/api/flight-instance-cabin/**"),
//                        HandlerFunctions.http()
//                )
//
//                .filter(LoadBalancerFilterFunctions.lb("seat-service"))
//                .before(this::jwtAuthFilter)
//                .build();
//    }
//
//    @Bean
//    public RouterFunction<ServerResponse> flightOpsServiceRoutes() {
//        return GatewayRouterFunctions.route("flight-ops-routes")
//                .route(RequestPredicates.path("/api/flights/**"), HandlerFunctions.http())
//                .route(RequestPredicates.path("/api/flight-instance/**"), HandlerFunctions.http())
//                .route(RequestPredicates.path("/api/flight-schedule/**"), HandlerFunctions.http())
//                .filter(LoadBalancerFilterFunctions.lb("flight-ops-service"))
//                .before(this::jwtAuthFilter)
//                .build();
//    }
//
//    @Bean
//    public RouterFunction<ServerResponse> pricingServiceRoutes() {
//        return GatewayRouterFunctions.route("pricing-service-routes")
//                .route(RequestPredicates.path("/api/fares/**"), HandlerFunctions.http())
//                .route(RequestPredicates.path("/api/fare-rules/**"), HandlerFunctions.http())
//                .route(RequestPredicates.path("/api/baggage-policies/**"), HandlerFunctions.http())
//                .filter(LoadBalancerFilterFunctions.lb("pricing-service"))
//                .before(this::jwtAuthFilter)
//                .build();
//    }
//
//    @Bean
//    public RouterFunction<ServerResponse> AncillaryServiceRoutes() {
//        return GatewayRouterFunctions.route("ancillary-service-routes")
//                .route(RequestPredicates.path("/api/meals/**"), HandlerFunctions.http())
//                .route(RequestPredicates.path("/api/ancillaries/**"), HandlerFunctions.http())
//                .route(RequestPredicates.path("/api/insurance-coverages/**"), HandlerFunctions.http())
//                .route(RequestPredicates.path("/api/flight-meals/**"), HandlerFunctions.http())
//                .route(RequestPredicates.path("/api/flight-cabin-ancillaries/**"), HandlerFunctions.http())
//                .filter(LoadBalancerFilterFunctions.lb("ancillary-service"))
//                .before(this::jwtAuthFilter)
//                .build();
//    }
//
//    @Bean
//    @Order(2)
//    public RouterFunction<ServerResponse> LocationServiceRoutes() {
//        return GatewayRouterFunctions.route("Location-service-routes")
//                .route(RequestPredicates.path("/api/cities/**"), HandlerFunctions.http())
//                .route(RequestPredicates.path("/api/airports/**"), HandlerFunctions.http())
//                .filter(LoadBalancerFilterFunctions.lb("Location-service"))
//                .before(this::jwtAuthFilter)
//
//                .build();
//    }
//
//    @Bean
//    public RouterFunction<ServerResponse> bookingServiceRoutes() {
//        return GatewayRouterFunctions.route("booking-service-routes")
//                .route(RequestPredicates.path("/api/bookings/**"), HandlerFunctions.http())
//                .filter(LoadBalancerFilterFunctions.lb("booking-service"))
//                .before(this::jwtAuthFilter)
//
//                .build();
//    }
//
//    @Bean
//    public RouterFunction<ServerResponse> paymentServiceRoutes() {
//        return GatewayRouterFunctions.route("payment-service-routes")
//                .route(RequestPredicates.path("/api/payments/**"), HandlerFunctions.http())
//                .filter(LoadBalancerFilterFunctions.lb("payment-service"))
//                .before(this::jwtAuthFilter)
//                .build();
//    }
//
//    public ServerRequest jwtAuthFilter(ServerRequest request) {
//
//        String authHeader = request.headers()
//                .firstHeader(JwtConstant.JWT_HEADER);
//
//        // Step 1: Check authorization header
//        if (authHeader == null ||
//                !authHeader.startsWith(JwtConstant.TOKEN_PREFIX)) {
//
//            throw new ResponseStatusException(
//                    HttpStatus.UNAUTHORIZED,
//                    "Missing or invalid authorization token"
//            );
//        }
//
//        // Step 2: Extract JWT token
//        String token = authHeader.substring(
//                JwtConstant.TOKEN_PREFIX.length()
//        );
//
//        // Step 3: Validate JWT token
//        if (!jwtUtil.isTokenValid(token)) {
//
//            throw new ResponseStatusException(
//                    HttpStatus.UNAUTHORIZED,
//                    "Invalid or expired JWT token"
//            );
//        }
//
//        // Step 4: Extract user information
//        String email = jwtUtil.extractEmail(token);
//        String authorities = jwtUtil.extractAuthorities(token);
//        Long userId = jwtUtil.extractUserId(token);
//
//        // Step 5: Forward user information to downstream service
//        return ServerRequest.from(request)
//                .headers(headers -> {
//                    headers.set("X-User-Id", String.valueOf(userId));
//                    headers.set("X-User-Email", email);
//                    headers.set("X-User-Roles", authorities);
//                })
//                .build();
//
//    }
//
//    private ServerRequest requireRole(ServerRequest request, String role) {
//        String roles = request.headers().firstHeader("X-User-Roles");
//
//        if (roles == null || !roles.contains(role)) {
//            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
//                    "access denied, required role '" + role + "'");
//        }
//        return request;
//    }


}
