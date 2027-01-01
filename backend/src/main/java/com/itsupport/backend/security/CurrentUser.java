package com.itsupport.backend.security;

import com.itsupport.backend.exception.UnauthorizedException;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.stereotype.Component;

@Component
public class CurrentUser {


    public Long getUserId() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (!(authentication
                instanceof JwtAuthenticationToken jwtToken)
                || !authentication.isAuthenticated()) {

            throw new UnauthorizedException(
                    "Authentication is required."
            );
        }

        try {

            return Long.valueOf(jwtToken.getName());

        } catch (NumberFormatException exception) {

            throw new UnauthorizedException(
                    "Invalid authenticated account."
            );
        }
    }


    public boolean isAdmin() {

        getUserId();

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        return authentication.getAuthorities()

                .stream()

                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_ADMIN")
                );
    }
}