package com.itsupport.backend.security;

import com.itsupport.backend.entity.User;
import com.itsupport.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;

import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GoogleOidcUserService
        extends OidcUserService {

    private final UserRepository userRepository;

    @Override
    public OidcUser loadUser(
            OidcUserRequest userRequest
    ) throws OAuth2AuthenticationException {

        OidcUser oidcUser = super.loadUser(userRequest);

        String email = oidcUser.getIdToken().getEmail();

        String googleSubject = oidcUser.getSubject();

        Boolean emailVerified =
                oidcUser.getIdToken().getEmailVerified();

        if (email == null ||
                email.isBlank() ||
                googleSubject == null ||
                googleSubject.isBlank() ||
                !Boolean.TRUE.equals(emailVerified)) {

            throw authenticationError(
                    "invalid_google_account",
                    "Google identity could not be verified."
            );
        }

        User user = userRepository
                .findByGoogleSubject(googleSubject)
                .orElse(null);

        if (user == null) {

            user = userRepository
                    .findByEmailIgnoreCase(email)
                    .orElseThrow(() ->
                            authenticationError(
                                    "register_first",
                                    "Please register first."
                            )
                    );
        }

        if (!user.isActive()) {

            throw authenticationError(
                    "account_inactive",
                    "This account has been deactivated."
            );
        }

        if (user.getGoogleSubject() != null &&
                !user.getGoogleSubject().equals(googleSubject)) {

            throw authenticationError(
                    "google_account_mismatch",
                    "Google account does not match."
            );
        }

        return oidcUser;
    }

    private OAuth2AuthenticationException authenticationError(
            String code,
            String message
    ) {

        return new OAuth2AuthenticationException(

                new OAuth2Error(code),

                message

        );
    }
}