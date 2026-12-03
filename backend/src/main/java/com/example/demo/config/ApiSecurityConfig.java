package com.example.demo.config;
import org.springframework.context.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class ApiSecurityConfig {
 @Bean @Order(1) SecurityFilterChain apiSecurity(HttpSecurity http) throws Exception {
  AuthenticationEntryPoint unauthorized = (request, response, error) -> {
   response.setStatus(401);
   response.setHeader("WWW-Authenticate", "Basic realm=\"DSSShop\"");
   response.setContentType("application/json");
   response.getWriter().write("{\"error\":\"Unauthorized\"}");
  };
  return http.securityMatcher("/api/**")
   .authorizeHttpRequests(a -> a
    .requestMatchers(HttpMethod.GET,"/api/products","/api/products/*","/api/stores").permitAll()
    .requestMatchers("/api/admin/**").hasRole("ADMIN")
    .requestMatchers(HttpMethod.POST,"/api/products").hasRole("ADMIN")
    .requestMatchers(HttpMethod.PUT,"/api/products/*").hasRole("ADMIN")
    .requestMatchers(HttpMethod.DELETE,"/api/products/*").hasRole("ADMIN")
    .requestMatchers(HttpMethod.POST,"/api/orders").hasAnyRole("USER","ADMIN")
    .anyRequest().denyAll())
   .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .requestCache(c -> c.disable())
   .exceptionHandling(e -> e.authenticationEntryPoint(unauthorized)
    .accessDeniedHandler((request, response, error) -> {
     response.setStatus(403);
     response.setContentType("application/json");
     response.getWriter().write("{\"error\":\"Forbidden\"}");
    }))
   .csrf(c -> c.disable()).httpBasic(basic -> basic.authenticationEntryPoint(unauthorized)).build();
 }
}
