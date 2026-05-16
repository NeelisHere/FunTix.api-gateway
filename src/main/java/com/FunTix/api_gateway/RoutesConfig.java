package com.FunTix.api_gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.UUID;

@Configuration
public class RoutesConfig {
    public static final String BOOKING_SERVICE = "booking-service";
    public static final String INVENTORY_SERVICE = "inventory-service";
    public static final String ORDER_SERVICE = "order-service";

    public static final String INVENTORY_CIRCUIT_BREAKER = "inventoryCircuitBreaker";
    public static final String BOOKING_CIRCUIT_BREAKER = "bookingCircuitBreaker";

    public static final String INVENTORY_FALLBACK_URI = "forward:/fallback/inventory";
    public static final String BOOKING_FALLBACK_URI = "forward:/fallback/booking";
    public static final String ORDER_FALLBACK_URI = "forward:/fallback/order";

    public static final String BASE_API_URL = "/api/v1";

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route(INVENTORY_SERVICE, routeSpec -> routeSpec
                        .path(BASE_API_URL + "/inventory/**")
                        .filters(f -> f
                                .circuitBreaker(config -> config
                                        .setName(INVENTORY_CIRCUIT_BREAKER)
                                        .setFallbackUri(INVENTORY_FALLBACK_URI)
                                ).retry(r -> r
                                        .setRetries(2)
                                        .setBackoff(Duration.ofSeconds(2), Duration.ofSeconds(2), 1, false)
                                )
                        )
                        .uri("lb://" + INVENTORY_SERVICE)
                )
                .route(BOOKING_SERVICE, routeSpec -> routeSpec
                        .path(BASE_API_URL + "/booking/**")
                        .filters(f -> f
                                .circuitBreaker(config -> config.setFallbackUri(BOOKING_FALLBACK_URI))
                        )
                        .uri("lb://" + BOOKING_SERVICE)
                )
                .route(BOOKING_SERVICE, routeSpec -> routeSpec
                        .path(BASE_API_URL + "/customers/**")
                        .filters(f -> f
                                .circuitBreaker(config -> config
                                        .setName(BOOKING_CIRCUIT_BREAKER)
                                        .setFallbackUri(BOOKING_FALLBACK_URI)
                                ).retry(r -> r
                                        .setRetries(2)
                                        .setBackoff(Duration.ofSeconds(2), Duration.ofSeconds(2), 1, false)
                                )
                        )
                        .uri("lb://" + BOOKING_SERVICE)
                )
                .route(ORDER_SERVICE, routeSpec -> routeSpec
                        .path(BASE_API_URL + "/orders/**")
                        .filters(f -> f
                                .circuitBreaker(config -> config.setFallbackUri(ORDER_FALLBACK_URI))
                        )
                        .uri("lb://" + ORDER_SERVICE)
                )
                .build();
    }
}
