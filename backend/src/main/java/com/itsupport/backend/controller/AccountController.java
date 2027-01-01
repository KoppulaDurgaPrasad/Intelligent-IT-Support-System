package com.itsupport.backend.controller;

import com.itsupport.backend.dto.request.UpdateProfileRequest;
import com.itsupport.backend.dto.request.ChangePasswordRequest;
import com.itsupport.backend.dto.response.UserResponse;

import com.itsupport.backend.security.CurrentUser;
import com.itsupport.backend.service.UserService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/account")
@RequiredArgsConstructor
public class AccountController {

    private final UserService userService;
    private final CurrentUser currentUser;


    @GetMapping("/profile")
    public ResponseEntity<UserResponse> getProfile() {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(
                        userService.getMyProfile(
                                currentUser.getUserId()
                        )
                );
    }

    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateProfile(

            @Valid @RequestBody UpdateProfileRequest request

    ) {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(
                        userService.updateProfile(
                                currentUser.getUserId(),
                                request
                        )
                );
    }

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(

            @Valid @RequestBody ChangePasswordRequest request

    ) {

        userService.changePassword(
                currentUser.getUserId(),
                request
        );

        return ResponseEntity.noContent().build();
    }
}