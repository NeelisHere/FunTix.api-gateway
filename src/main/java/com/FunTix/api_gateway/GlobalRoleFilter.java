package com.FunTix.api_gateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.lang.reflect.MalformedParameterizedTypeException;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalRoleFilter implements GlobalFilter {
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        log.info("PATH: {}", exchange.getRequest().getPath());

        return exchange.getPrincipal()
                .doOnNext(p -> log.info("PRINCIPAL FOUND: {}", p))
                .switchIfEmpty(Mono.fromRunnable(() -> log.info("NO PRINCIPAL")))
                .cast(JwtAuthenticationToken.class)
                .flatMap(auth -> {
                    Jwt jwt = auth.getToken();
                    List<String> roles = jwt.getClaim("groups");
                    log.info(roles.toString());
                    ServerHttpRequest request = exchange.getRequest()
                            .mutate()
                            .headers(headers -> headers
                                    .add("X-Roles", String.join(",", roles))
                            ).build();
                    return chain.filter(exchange.mutate().request(request).build());
                });
    }
}
