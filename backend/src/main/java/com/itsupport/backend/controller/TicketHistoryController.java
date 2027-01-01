package com.itsupport.backend.controller;

import com.itsupport.backend.dto.response.PageResponse;
import com.itsupport.backend.dto.response.TicketHistoryResponse;

import com.itsupport.backend.security.CurrentUser;

import com.itsupport.backend.service.TicketHistoryService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class TicketHistoryController {

    private final TicketHistoryService ticketHistoryService;

    private final CurrentUser currentUser;

    @GetMapping("/tickets/{ticketId}/history")
    public ResponseEntity<PageResponse<TicketHistoryResponse>>
    getUserTicketHistory(

            @PathVariable Long ticketId,

            @PageableDefault(size = 20)
            Pageable pageable

    ) {

        return success(
                ticketHistoryService.getUserTicketHistory(

                        ticketId,

                        currentUser.getUserId(),

                        pageable
                )
        );
    }

    @GetMapping("/admin/tickets/{ticketId}/history")
    public ResponseEntity<PageResponse<TicketHistoryResponse>>
    getAdminTicketHistory(

            @PathVariable Long ticketId,

            @PageableDefault(size = 20)
            Pageable pageable

    ) {

        return success(
                ticketHistoryService.getAdminTicketHistory(

                        ticketId,

                        currentUser.getUserId(),

                        pageable
                )
        );
    }


    @GetMapping("/admin/history/recent")
    public ResponseEntity<List<TicketHistoryResponse>>
    getRecentActivities(

            @RequestParam(defaultValue = "10")
            int limit

    ) {

        return success(
                ticketHistoryService.getRecentActivities(

                        currentUser.getUserId(),

                        limit
                )
        );
    }

    private <T> ResponseEntity<T> success(T data) {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(data);
    }
}