package com.example.authentication_system.authorization;

import com.example.authentication_system.shared.PlatformScopes;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.util.matcher.MediaTypeRequestMatcher;

import java.util.HashSet;
import java.util.Set;

/**
 * Three filter chains, in order:
 *  1. Authorization server protocol endpoints (/oauth2/**, discovery, jwks, userinfo, logout).
 *  2. Management API (/api/v1/**): stateless, bearer JWT issued by this server, needs the management scope.
 *  3. Everything else: hosted login page (form login + session) and the public /api/auth/** endpoints.
 */

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    @Order(1)
    SecurityFilterChain authorizationServerChain(HttpSecurity http) throws Exception {
        // Only real browsers (Accept: text/html) are redirected to the sign-in page; "*/*" callers such as
        // Postman or a backend token request get a plain 401 instead of an HTML page.
        MediaTypeRequestMatcher htmlOnly = new MediaTypeRequestMatcher(MediaType.TEXT_HTML);
        htmlOnly.setIgnoredMediaTypes(Set.of(MediaType.ALL));

        http
                .oauth2AuthorizationServer(authorizationServer -> {
                    http.securityMatcher(authorizationServer.getEndpointsMatcher());
                    authorizationServer.oidc(Customizer.withDefaults());
                })
                .authorizeHttpRequests(a -> a.anyRequest().authenticated())
                .oauth2ResourceServer(rs -> rs.jwt(Customizer.withDefaults()))
                .exceptionHandling(e -> e.defaultAuthenticationEntryPointFor(
                        new LoginUrlAuthenticationEntryPoint("/login"), htmlOnly));
        return http.build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain managementApiChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/api/v1/**")
                .authorizeHttpRequests(a -> a.anyRequest().hasAuthority("SCOPE_" + PlatformScopes.MANAGE))
                .oauth2ResourceServer(rs -> rs.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter())))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.disable());
        return http.build();
    }

    @Bean
    @Order(3)
    SecurityFilterChain defaultChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(a -> a
                        // The hosted pages must be reachable without signing in, or nobody could register or recover.
                        .requestMatchers("/login", "/register", "/forgot-password", "/reset-password",
                                "/argus.css", "/error", "/api/auth/**").permitAll()
                        .anyRequest().authenticated())
                // CSRF stays ON for the pages (Thymeleaf adds the token to every form). Only the public JSON API is exempt.
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/auth/**"))
                .formLogin(form -> form
                        .loginPage("/login")              // our page instead of Spring's default
                        .usernameParameter("email")       // the field is called "email": login is by email
                        .failureUrl("/login?error"))      // one generic message for every kind of failure
                .headers(h -> h
                        // Pages load only their own CSS plus the client's https logo. frame-ancestors blocks clickjacking.
                        // No form-action directive on purpose: Chrome applies it to the redirect back to the app.
                        .contentSecurityPolicy(csp -> csp.policyDirectives(
                                "default-src 'self'; img-src 'self' https:; frame-ancestors 'none'"))
                        // Reset tokens travel in the URL, so never leak them through the Referer header.
                        .referrerPolicy(r -> r.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER)));
        return http.build();
    }

    private JwtAuthenticationConverter jwtConverter() {
        JwtGrantedAuthoritiesConverter scopes = new JwtGrantedAuthoritiesConverter();
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("roles");
        roles.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Set<GrantedAuthority> all = new HashSet<>(scopes.convert(jwt));
            all.addAll(roles.convert(jwt));
            return all;
        });
        return converter;
    }

    /** New hashes get a {bcrypt} prefix; existing un-prefixed BCrypt hashes still verify. */
    @Bean
    PasswordEncoder passwordEncoder() {
        DelegatingPasswordEncoder encoder =
                (DelegatingPasswordEncoder) PasswordEncoderFactories.createDelegatingPasswordEncoder();
        encoder.setDefaultPasswordEncoderForMatches(new BCryptPasswordEncoder());
        return encoder;
    }
}