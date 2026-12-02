package com.gerenciar.financas.user.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

import java.util.UUID;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            UserAuthenticationProvider authenticationProvider,
            Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter
    ) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider)
                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**"
                        ).hasAnyRole("USER", "SERVICE")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/users",
                                "/users/authenticate"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/users"
                        ).hasRole("SERVICE")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/users/*"
                        ).hasAnyRole("USER", "SERVICE")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/users/*"
                        ).hasRole("USER")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/users/*"
                        ).hasRole("USER")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/users/import"
                        ).hasRole("SERVICE")

                        .anyRequest().authenticated()
                )
                .httpBasic(Customizer.withDefaults())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt
                                .jwtAuthenticationConverter(jwtAuthenticationConverter)
                        )
                );

        return http.build();
    }

    @Bean
    public Converter<Jwt, AbstractAuthenticationToken> jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        authoritiesConverter.setAuthoritiesClaimName("roles");
        authoritiesConverter.setAuthorityPrefix("ROLE_");

        return jwt -> {
            AuthenticatedUser principal = AuthenticatedUser.user(
                    UUID.fromString(jwt.getSubject()),
                    jwt.getClaimAsString("name"),
                    jwt.getClaimAsString("email")
            );

            return UsernamePasswordAuthenticationToken.authenticated(
                    principal,
                    jwt,
                    authoritiesConverter.convert(jwt)
            );
        };
    }
}
