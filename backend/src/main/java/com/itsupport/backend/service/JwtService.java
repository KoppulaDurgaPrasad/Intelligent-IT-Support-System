package com.itsupport.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.Duration;
import java.time.temporal.ChronoUnit;

import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final String issuer;
    private final String audience;
    private final Duration expiration;

    public JwtService(

            JwtEncoder jwtEncoder,

            @Value("${app.jwt.issuer}") String issuer,

            @Value("${app.jwt.audience}") String audience,

            @Value("${app.jwt.expiration-minutes}")
            long expirationMinutes

    ) {

        if (expirationMinutes <= 0) {

            throw new IllegalArgumentException(
                    "JWT expiration must be positive."
            );
        }

        this.jwtEncoder = jwtEncoder;
        this.issuer = issuer;
        this.audience = audience;

        this.expiration =
                Duration.ofMinutes(expirationMinutes);
    }

    public GeneratedToken generateToken(
            AuthService.AuthenticatedAccount account
    ) {

        Instant now = Instant.now()
                .truncatedTo(ChronoUnit.SECONDS);

        Instant expiresAt = now.plus(expiration);

        JwtClaimsSet claims = JwtClaimsSet.builder()

                .issuer(issuer)

                .subject(account.userId().toString())

                .audience(List.of(audience))

                .issuedAt(now)

                .notBefore(now)

                .expiresAt(expiresAt)

                .id(UUID.randomUUID().toString())

                .claim("email", account.email())

                .claim("role", account.role().name())

                .claim(
                        "token_version",
                        account.tokenVersion()
                )

                .build();

        JwsHeader header = JwsHeader
                .with(MacAlgorithm.HS256)
                .type("JWT")
                .build();
        Jwt jwt = jwtEncoder.encode(

                JwtEncoderParameters.from(
                        header,
                        claims
                )
        );

        return new GeneratedToken(

                jwt.getTokenValue(),

                "Bearer",

                expiration.toSeconds()

        );
    }

    public record GeneratedToken(

            String accessToken,

            String tokenType,

            long expiresIn

    ) {
    }
}