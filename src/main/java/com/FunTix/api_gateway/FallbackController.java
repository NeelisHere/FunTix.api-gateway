package com.FunTix.api_gateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping(path = "/fallback")
public class FallbackController {
    @GetMapping(path = "/inventory")
    public Mono<ResponseEntity<Map<String, String>>> inventoryServiceFallback() {
        return fallback(RoutesConfig.INVENTORY_SERVICE);
    }

    @RequestMapping(path = "/booking")
    public Mono<ResponseEntity<Map<String, String>>> bookingServiceFallback() {
        return fallback(RoutesConfig.BOOKING_SERVICE);
    }

    @GetMapping(path = "/order")
    public Mono<ResponseEntity<Map<String, String>>> orderServiceFallback() {
        return fallback(RoutesConfig.ORDER_SERVICE);
    }

    private Mono<ResponseEntity<Map<String, String>>> fallback(String serviceId) {
        log.info("Service temporarily unavailable, please try again later!");
        ResponseEntity<Map<String, String>> response = ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("message", serviceId + " temporarily unavailable, please try again later!"));
        return Mono.just(response);
    }
}
