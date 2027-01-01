package com.itsupport.backend.config;

import com.itsupport.backend.security.GoogleOidcUserService;
import com.itsupport.backend.security.JwtAccountAuthenticationConverter;
import com.itsupport.backend.security.OAuth2SuccessHandler;
import com.itsupport.backend.security.OAuth2FailureHandler;

import jakarta.servlet.DispatcherType;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;

import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.oauth2.client.web.HttpSessionOAuth2AuthorizedClientRepository;

import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAccountAuthenticationConverter
            jwtAccountAuthenticationConverter;

    private final GoogleOidcUserService
            googleOidcUserService;

    private final OAuth2SuccessHandler
            oauth2SuccessHandler;

    private final OAuth2FailureHandler
            oauth2FailureHandler;

    @Value("${app.frontend.url}")
    private String frontendUrl;


    @Bean
    @Order(1)
    public SecurityFilterChain googleOAuthFilterChain(
            HttpSecurity http
    ) throws Exception {

        http

                .securityMatcher(

                        "/oauth2/authorization/google",

                        "/login/oauth2/code/google",

                        "/api/auth/google/**"
                )

                .cors(cors ->
                        cors.configurationSource(
                                googleCorsConfigurationSource()
                        )
                )

                .csrf(csrf ->
                        csrf.csrfTokenRepository(
                                new HttpSessionCsrfTokenRepository()
                        )
                )


                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.IF_REQUIRED
                        )
                )

                .formLogin(AbstractHttpConfigurer::disable)

                .httpBasic(AbstractHttpConfigurer::disable)

                .logout(AbstractHttpConfigurer::disable)

                .requestCache(AbstractHttpConfigurer::disable)

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.OPTIONS,
                                "/api/auth/google/**"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,

                                "/oauth2/authorization/google",

                                "/login/oauth2/code/google",

                                "/api/auth/google/csrf"

                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/google/exchange"
                        ).permitAll()

                        .anyRequest().denyAll()
                )


                .oauth2Login(oauth2 -> oauth2

                        .authorizedClientRepository(
                                new HttpSessionOAuth2AuthorizedClientRepository()
                        )

                        .userInfoEndpoint(userInfo ->
                                userInfo.oidcUserService(
                                        googleOidcUserService
                                )
                        )

                        .successHandler(
                                oauth2SuccessHandler
                        )

                        .failureHandler(
                                oauth2FailureHandler
                        )
                );

        return http.build();
    }


    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http

                .cors(cors ->
                        cors.configurationSource(
                                apiCorsConfigurationSource()
                        )
                )
                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .formLogin(AbstractHttpConfigurer::disable)

                .httpBasic(AbstractHttpConfigurer::disable)

                .logout(AbstractHttpConfigurer::disable)

                .requestCache(AbstractHttpConfigurer::disable)

                .authorizeHttpRequests(auth -> auth

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.OPTIONS,
                                "/**"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.POST,

                                "/api/auth/register",

                                "/api/auth/login"

                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,

                                "/api/auth/departments"

                        ).permitAll()


                        .requestMatchers(

                                "/api/admin/**",

                                "/api/dashboard/admin"

                        ).hasRole("ADMIN")


                        .requestMatchers(

                                "/api/tickets/**",

                                "/api/dashboard/user"

                        ).hasRole("USER")


                        .requestMatchers(
                                "/api/account/**"
                        ).hasAnyRole(
                                "USER",
                                "ADMIN"
                        )

                        .anyRequest().denyAll()
                )

                .oauth2ResourceServer(oauth2 -> oauth2

                        .jwt(jwt -> jwt

                                .jwtAuthenticationConverter(
                                        jwtAccountAuthenticationConverter
                                )
                        )

                        .authenticationEntryPoint(
                                new BearerTokenAuthenticationEntryPoint()
                        )

                        .accessDeniedHandler(
                                new BearerTokenAccessDeniedHandler()
                        )
                );

        return http.build();
    }


    private CorsConfigurationSource
    googleCorsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of(frontendUrl)
        );

        configuration.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "OPTIONS"
                )
        );

        configuration.setAllowedHeaders(
                List.of(
                        "Content-Type",
                        "Accept",
                        "X-CSRF-TOKEN"
                )
        );

        configuration.setAllowCredentials(true);

        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration
        );

        return source;
    }

    private CorsConfigurationSource
    apiCorsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of(frontendUrl)
        );

        configuration.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE",
                        "OPTIONS"
                )
        );

        configuration.setAllowedHeaders(
                List.of(
                        "Authorization",
                        "Content-Type",
                        "Accept"
                )
        );

        configuration.setAllowCredentials(false);

        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration
        );

        return source;
    }
}