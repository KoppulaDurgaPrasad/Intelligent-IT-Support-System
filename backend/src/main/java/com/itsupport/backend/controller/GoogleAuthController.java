package com.itsupport.backend.controller;

import com.itsupport.backend.dto.request.GoogleExchangeRequest;
import com.itsupport.backend.dto.response.LoginResponse;

import com.itsupport.backend.exception.UnauthorizedException;

import com.itsupport.backend.security.PendingGoogleLogin;

import com.itsupport.backend.service.AuthService;
import com.itsupport.backend.service.GoogleAuthService;
import com.itsupport.backend.service.JwtService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.web.csrf.CsrfToken;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth/google")
@RequiredArgsConstructor
public class GoogleAuthController {

    private final GoogleAuthService googleAuthService;

    private final JwtService jwtService;


    @GetMapping("/csrf")
    public ResponseEntity<CsrfResponse> getCsrfToken(

            HttpServletRequest request,

            CsrfToken csrfToken

    ) {

        PendingGoogleLogin.OneTimeLogin login =
                getPendingLogin(request);

        if (!login.isAvailable()) {

            throw new UnauthorizedException(
                    "Google authentication has expired."
            );
        }

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(
                        new CsrfResponse(

                                csrfToken.getHeaderName(),

                                csrfToken.getToken()

                        )
                );
    }


    @PostMapping(
            value = "/exchange",
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<LoginResponse> exchange(

            HttpServletRequest request,

            @Valid @RequestBody
            GoogleExchangeRequest exchangeRequest

    ) {

        HttpSession session =
                request.getSession(false);

        PendingGoogleLogin.OneTimeLogin oneTimeLogin =
                getPendingLogin(request);

        PendingGoogleLogin pendingLogin =
                oneTimeLogin.consume();

        if (pendingLogin == null) {

            throw new UnauthorizedException(
                    "Google authentication has expired or already been used."
            );
        }

        try {


            AuthService.AuthenticatedAccount account =
                    googleAuthService.completeLogin(

                            pendingLogin,

                            exchangeRequest.password()

                    );


            JwtService.GeneratedToken token =
                    jwtService.generateToken(account);


            LoginResponse response =
                    LoginResponse.builder()

                            .accessToken(
                                    token.accessToken()
                            )

                            .tokenType(
                                    token.tokenType()
                            )

                            .expiresIn(
                                    token.expiresIn()
                            )

                            .user(account.profile())

                            .build();

            return ResponseEntity.ok()

                    .cacheControl(CacheControl.noStore())

                    .body(response);

        } finally {

            if (session != null) {

                try {

                    session.invalidate();

                } catch (IllegalStateException ignored) {

                }
            }
        }
    }


    private PendingGoogleLogin.OneTimeLogin
    getPendingLogin(HttpServletRequest request) {

        HttpSession session =
                request.getSession(false);

        if (session == null) {

            throw new UnauthorizedException(
                    "Google authentication session not found."
            );
        }

        Object attribute = session.getAttribute(
                PendingGoogleLogin.SESSION_ATTRIBUTE
        );

        if (!(attribute instanceof
                PendingGoogleLogin.OneTimeLogin login)) {

            throw new UnauthorizedException(
                    "Google authentication is required."
            );
        }

        return login;
    }

    public record CsrfResponse(

            String headerName,

            String token

    ) {
    }
}