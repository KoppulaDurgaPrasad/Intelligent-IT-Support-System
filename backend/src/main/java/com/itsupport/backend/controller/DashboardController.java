package com.itsupport.backend.controller;

import com.itsupport.backend.dto.response.AdminDashboardResponse;
import com.itsupport.backend.dto.response.UserDashboardResponse;

import com.itsupport.backend.security.CurrentUser;
import com.itsupport.backend.service.DashboardService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final CurrentUser currentUser;


    @GetMapping("/user")
    public ResponseEntity<UserDashboardResponse>
    getUserDashboard() {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(
                        dashboardService.getUserDashboard(
                                currentUser.getUserId()
                        )
                );
    }


    @GetMapping("/admin")
    public ResponseEntity<AdminDashboardResponse>
    getAdminDashboard() {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(
                        dashboardService.getAdminDashboard(
                                currentUser.getUserId()
                        )
                );
    }
}