package com.itsupport.backend.controller;

import com.itsupport.backend.dto.request.LoginRequest;
import com.itsupport.backend.dto.request.RegisterRequest;

import com.itsupport.backend.dto.response.DepartmentOptionResponse;
import com.itsupport.backend.dto.response.LoginResponse;
import com.itsupport.backend.dto.response.UserResponse;

import com.itsupport.backend.service.AuthService;
import com.itsupport.backend.service.DepartmentService;
import com.itsupport.backend.service.JwtService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final DepartmentService departmentService;


    @GetMapping("/departments")
    public ResponseEntity<List<DepartmentOptionResponse>>
    getEmployeeDepartments() {

        List<DepartmentOptionResponse> departments =
                departmentService.getEmployeeDepartments()

                        .stream()

                        .map(department ->
                                new DepartmentOptionResponse(
                                        department.getId(),
                                        department.getName()
                                )
                        )

                        .toList();

        return ResponseEntity.ok(departments);
    }


    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(

            @Valid @RequestBody RegisterRequest request

    ) {

        UserResponse response =
                authService.register(request);

        return ResponseEntity

                .status(HttpStatus.CREATED)

                .cacheControl(CacheControl.noStore())

                .body(response);
    }


    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(

            @Valid @RequestBody LoginRequest request

    ) {

        AuthService.AuthenticatedAccount account =
                authService.authenticate(request);

        JwtService.GeneratedToken generatedToken =
                jwtService.generateToken(account);

        LoginResponse response =
                LoginResponse.builder()

                        .accessToken(
                                generatedToken.accessToken()
                        )

                        .tokenType(
                                generatedToken.tokenType()
                        )

                        .expiresIn(
                                generatedToken.expiresIn()
                        )

                        .user(account.profile())

                        .build();

        return ResponseEntity

                .ok()

                .cacheControl(CacheControl.noStore())

                .body(response);
    }
}