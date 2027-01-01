package com.itsupport.backend.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;

import org.springframework.security.oauth2.core.OAuth2AuthenticationException;

import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
@Slf4j
public class OAuth2FailureHandler
        implements AuthenticationFailureHandler {

    @Value("${app.frontend.url}")
    private String frontendUrl;

    @Override
    public void onAuthenticationFailure(

            HttpServletRequest request,

            HttpServletResponse response,

            AuthenticationException exception

    ) throws IOException, ServletException {

        String errorCode = "google_login_failed";


        if (exception instanceof
                OAuth2AuthenticationException oauthException) {

            errorCode = oauthException
                    .getError()
                    .getErrorCode();
        }


        SecurityContextHolder.clearContext();

        HttpSession session =
                request.getSession(false);

        if (session != null) {

            session.invalidate();
        }


        response.setHeader(
                "Cache-Control",
                "no-store"
        );


        String redirectUrl = switch (errorCode) {

            case "register_first" ->
                    frontendUrl
                            + "/register?error=register_first";

            case "account_inactive" ->
                    frontendUrl
                            + "/login?error=account_inactive";

            case "google_account_mismatch" ->
                    frontendUrl
                            + "/login?error=google_account_mismatch";

            case "invalid_google_account" ->
                    frontendUrl
                            + "/login?error=invalid_google_account";

            case "access_denied" ->
                    frontendUrl
                            + "/login?error=google_cancelled";

            default ->
                    frontendUrl
                            + "/login?error=google_login_failed";
        };

        log.warn("Google authentication was unsuccessful.");

        response.sendRedirect(redirectUrl);
    }
}