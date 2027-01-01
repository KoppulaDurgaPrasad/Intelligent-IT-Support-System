package com.itsupport.backend.service;

import com.itsupport.backend.entity.User;
import com.itsupport.backend.exception.UnauthorizedException;
import com.itsupport.backend.mapper.UserMapper;
import com.itsupport.backend.repository.UserRepository;
import com.itsupport.backend.security.PendingGoogleLogin;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class GoogleAuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;


    @Transactional(readOnly = true)
    public PendingGoogleLogin prepareLogin(
            OidcUser oidcUser
    ) {

        String email =
                oidcUser.getIdToken().getEmail();

        String googleSubject =
                oidcUser.getIdToken().getSubject();

        if (email == null ||
                email.isBlank() ||
                googleSubject == null ||
                googleSubject.isBlank() ||
                !Boolean.TRUE.equals(
                        oidcUser.getIdToken().getEmailVerified()
                )) {

            throw oauthError("invalid_google_account");
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        User user = userRepository
                .findByGoogleSubject(googleSubject)
                .orElse(null);

        if (user == null) {

            user = userRepository
                    .findByEmailIgnoreCase(email)
                    .orElseThrow(() ->
                            oauthError("register_first")
                    );
        }

        if (!user.isActive()) {

            throw oauthError("account_inactive");
        }

        if (user.getGoogleSubject() != null &&
                !googleSubject.equals(
                        user.getGoogleSubject()
                )) {

            throw oauthError(
                    "google_account_mismatch"
            );
        }

        boolean requiresLink =
                user.getGoogleSubject() == null;

        return new PendingGoogleLogin(

                user.getId(),

                googleSubject,

                email,

                requiresLink,

                user.getEffectiveTokenVersion(),

                Instant.now().plusSeconds(300)

        );
    }

    @Transactional
    public AuthService.AuthenticatedAccount completeLogin(

            PendingGoogleLogin pendingLogin,

            String password

    ) {

        if (pendingLogin == null ||
                !Instant.now().isBefore(
                        pendingLogin.expiresAt()
                )) {

            throw new UnauthorizedException(
                    "Google authentication has expired."
            );
        }

        User user = userRepository
                .findByIdForUpdate(
                        pendingLogin.userId()
                )
                .orElseThrow(() ->
                        new UnauthorizedException(
                                "Invalid account."
                        )
                );

        if (!user.isActive() ||
                user.getEffectiveTokenVersion()
                        != pendingLogin.tokenVersion()) {

            throw new UnauthorizedException(
                    "Please authenticate again."
            );
        }

        if (user.getGoogleSubject() != null &&
                !user.getGoogleSubject().equals(
                        pendingLogin.googleSubject()
                )) {

            throw new UnauthorizedException(
                    "Google account does not match."
            );
        }

        if (pendingLogin.requiresLink()) {

            if (!user.getEmail().equalsIgnoreCase(
                    pendingLogin.email()
            )) {

                throw new UnauthorizedException(
                        "Account email does not match."
                );
            }

            validatePassword(user, password);

            User linkedUser = userRepository
                    .findByGoogleSubject(
                            pendingLogin.googleSubject()
                    )
                    .orElse(null);

            if (linkedUser != null &&
                    !linkedUser.getId().equals(
                            user.getId()
                    )) {

                throw new UnauthorizedException(
                        "Google account is already linked."
                );
            }

            if (user.getGoogleSubject() == null) {

                user.setGoogleSubject(
                        pendingLogin.googleSubject()
                );

                user.setTokenVersion(
                        user.getEffectiveTokenVersion() + 1
                );

                log.info(
                        "Google account linked. User ID: {}",
                        user.getId()
                );
            }
        }

        if (!pendingLogin.googleSubject().equals(
                user.getGoogleSubject()
        )) {

            throw new UnauthorizedException(
                    "Google account is not linked."
            );
        }
        user.setLastLogin(LocalDateTime.now());

        User savedUser =
                userRepository.saveAndFlush(user);

        log.info(
                "Google authentication successful. User ID: {}",
                savedUser.getId()
        );

        return new AuthService.AuthenticatedAccount(

                savedUser.getId(),

                savedUser.getEmail(),

                savedUser.getRole(),

                savedUser.getEffectiveTokenVersion(),

                userMapper.toResponse(savedUser)

        );
    }

    private void validatePassword(
            User user,
            String password
    ) {

        if (password == null ||
                password.isBlank() ||
                password.getBytes(
                        StandardCharsets.UTF_8
                ).length > 72 ||
                !passwordEncoder.matches(
                        password,
                        user.getPassword()
                )) {

            throw new UnauthorizedException(
                    "Invalid account password."
            );
        }
    }

    private OAuth2AuthenticationException oauthError(
            String code
    ) {

        return new OAuth2AuthenticationException(
                new OAuth2Error(code)
        );
    }
}