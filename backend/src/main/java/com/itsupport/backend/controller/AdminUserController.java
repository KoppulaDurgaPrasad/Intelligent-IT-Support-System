package com.itsupport.backend.controller;

import com.itsupport.backend.dto.request.AccountStatusRequest;

import com.itsupport.backend.dto.response.AdminOptionResponse;
import com.itsupport.backend.dto.response.PageResponse;
import com.itsupport.backend.dto.response.UserResponse;

import com.itsupport.backend.security.CurrentUser;
import com.itsupport.backend.service.UserService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserService userService;

    private final CurrentUser currentUser;


    @GetMapping
    public ResponseEntity<PageResponse<UserResponse>>
    getAllUsers(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(required = false)
            Boolean active

    ) {

        return success(
                userService.getAllUsers(

                        currentUser.getUserId(),

                        page,

                        size,

                        active
                )
        );
    }


    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserById(

            @PathVariable Long userId

    ) {

        return success(
                userService.getUserById(

                        currentUser.getUserId(),

                        userId
                )
        );
    }


    @PatchMapping("/{userId}/status")
    public ResponseEntity<UserResponse> updateAccountStatus(

            @PathVariable Long userId,

            @Valid @RequestBody
            AccountStatusRequest request

    ) {

        return success(
                userService.updateAccountStatus(

                        currentUser.getUserId(),

                        userId,

                        request.active()
                )
        );
    }


    @GetMapping("/assignable-admins")
    public ResponseEntity<List<AdminOptionResponse>>
    getAssignableAdmins() {

        return success(
                userService.getAssignableAdmins(
                        currentUser.getUserId()
                )
        );
    }


    private <T> ResponseEntity<T> success(T data) {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(data);
    }
}