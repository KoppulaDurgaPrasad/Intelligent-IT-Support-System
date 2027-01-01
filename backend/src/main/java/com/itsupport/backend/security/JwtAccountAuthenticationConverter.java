package com.itsupport.backend.security;

import com.itsupport.backend.entity.User;
import com.itsupport.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.core.convert.converter.Converter;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAccountAuthenticationConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UserRepository userRepository;


    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {

        Long userId = extractUserId(jwt);

        User user = userRepository.findById(userId)

                .orElseThrow(this::invalidToken);

        if (!user.isActive()) {

            throw invalidToken();
        }

        Object versionClaim =
                jwt.getClaims().get("token_version");

        if (!(versionClaim instanceof Integer)
                && !(versionClaim instanceof Long)) {

            throw invalidToken();
        }

        long tokenVersion =
                ((Number) versionClaim).longValue();

        if (tokenVersion !=
                user.getEffectiveTokenVersion()) {

            throw invalidToken();
        }

        Object tokenRole =
                jwt.getClaims().get("role");

        if (user.getRole() == null ||
                !user.getRole().name().equals(tokenRole)) {

            throw invalidToken();
        }


        SimpleGrantedAuthority authority =
                new SimpleGrantedAuthority(
                        "ROLE_" + user.getRole().name()
                );


        return new JwtAuthenticationToken(

                jwt,

                List.of(authority),

                user.getId().toString()

        );
    }


    private Long extractUserId(Jwt jwt) {

        try {

            Long userId =
                    Long.parseLong(jwt.getSubject());

            if (userId <= 0) {

                throw invalidToken();
            }

            return userId;

        } catch (NumberFormatException exception) {

            throw invalidToken();
        }
    }

    private InvalidBearerTokenException invalidToken() {

        return new InvalidBearerTokenException(
                "Invalid or expired access token."
        );
    }
}