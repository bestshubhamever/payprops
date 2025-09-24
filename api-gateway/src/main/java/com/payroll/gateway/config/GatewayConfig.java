package com.payroll.gateway.config;

import com.payroll.gateway.filter.JwtAuthenticationFilter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder, JwtAuthenticationFilter jwtFilter) {
        return builder.routes()
                .route("auth-service", r -> r.path("/api/auth/**")
                        .uri("lb://auth-service"))
                .route("employee-service", r -> r.path("/api/employees/**")
                        .filters(f -> f.filter(jwtFilter))
                        .uri("lb://employee-service"))
                .route("payroll-service", r -> r.path("/api/payroll/**")
                        .filters(f -> f.filter(jwtFilter))
                        .uri("lb://payroll-service"))
                .route("hr-service", r -> r.path("/api/hr/**")
                        .filters(f -> f.filter(jwtFilter))
                        .uri("lb://hr-service"))
                .route("reporting-service", r -> r.path("/api/reports/**")
                        .filters(f -> f.filter(jwtFilter))
                        .uri("lb://reporting-service"))
                .build();
    }
}