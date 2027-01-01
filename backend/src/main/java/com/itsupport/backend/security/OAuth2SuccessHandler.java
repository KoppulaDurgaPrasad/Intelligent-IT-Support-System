package com.itsupport.backend.security;

import com.itsupport.backend.service.GoogleAuthService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;

import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler
        implements AuthenticationSuccessHandler {

    private final GoogleAuthService googleAuthService;

    private final OAuth2FailureHandler failureHandler;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(

            HttpServletRequest request,

            HttpServletResponse response,

            Authentication authentication

    ) throws IOException, ServletException {

        if (!(authentication.getPrincipal()
                instanceof OidcUser oidcUser)) {

            failureHandler.onAuthenticationFailure(

                    request,

                    response,

                    new OAuth2AuthenticationException(
                            new OAuth2Error(
                                    "invalid_google_account"
                            )
                    )
            );

            return;
        }

        try {

            PendingGoogleLogin pendingLogin =
                    googleAuthService.prepareLogin(
                            oidcUser
                    );

            SecurityContextHolder.clearContext();

            HttpSession oldSession =
                    request.getSession(false);

            if (oldSession != null) {

                oldSession.invalidate();
            }

            HttpSession session =
                    request.getSession(true);

            session.setMaxInactiveInterval(300);

            session.setAttribute(

                    PendingGoogleLogin.SESSION_ATTRIBUTE,

                    new PendingGoogleLogin.OneTimeLogin(
                            pendingLogin
                    )
            );

            response.setHeader(
                    "Cache-Control",
                    "no-store"
            );

            if (pendingLogin.requiresLink()) {

                response.sendRedirect(
                        frontendUrl + "/oauth2/link"
                );

            } else {

                response.sendRedirect(
                        frontendUrl + "/oauth2/success"
                );
            }

        } catch (OAuth2AuthenticationException exception) {

            failureHandler.onAuthenticationFailure(

                    request,

                    response,

                    exception
            );
        }
    }
}