package com.corporatefinance.gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Routes are resolved through Eureka using the "lb://" scheme, so Spring Cloud
 * LoadBalancer distributes requests round-robin across every registered instance
 * of expense-service (e.g. ports 8082 and 8083).
 */
@Configuration
public class GatewayRoutes {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("auth-service", r -> r.path("/auth/**").uri("lb://auth-service"))
                .route("expense-service", r -> r.path("/api/expenses/**").uri("lb://expense-service"))
                .build();
    }
}
