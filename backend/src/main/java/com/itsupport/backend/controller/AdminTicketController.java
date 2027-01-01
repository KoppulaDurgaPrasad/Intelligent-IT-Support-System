package com.itsupport.backend.controller;

import com.itsupport.backend.dto.request.AssignTicketRequest;
import com.itsupport.backend.dto.request.ReviewTicketRequest;
import com.itsupport.backend.dto.request.UpdateTicketStatusRequest;

import com.itsupport.backend.dto.response.PageResponse;
import com.itsupport.backend.dto.response.TicketResponse;

import com.itsupport.backend.entity.enums.Priority;
import com.itsupport.backend.entity.enums.TicketStatus;

import com.itsupport.backend.security.CurrentUser;
import com.itsupport.backend.service.TicketService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/tickets")
@RequiredArgsConstructor
public class AdminTicketController {

    private final TicketService ticketService;

    private final CurrentUser currentUser;
    @GetMapping
    public ResponseEntity<PageResponse<TicketResponse>>
    getAllTickets(

            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable

    ) {

        return success(
                ticketService.getAllTickets(
                        currentUser.getUserId(),
                        pageable
                )
        );
    }


    @GetMapping("/{ticketId}")
    public ResponseEntity<TicketResponse> getTicketById(

            @PathVariable Long ticketId

    ) {

        return success(
                ticketService.getAdminTicketById(
                        currentUser.getUserId(),
                        ticketId
                )
        );
    }


    @PutMapping("/{ticketId}/review")
    public ResponseEntity<TicketResponse> reviewTicket(

            @PathVariable Long ticketId,

            @Valid @RequestBody ReviewTicketRequest request

    ) {

        return success(
                ticketService.reviewTicket(
                        currentUser.getUserId(),
                        ticketId,
                        request
                )
        );
    }


    @PutMapping("/{ticketId}/assign")
    public ResponseEntity<TicketResponse> assignTicket(

            @PathVariable Long ticketId,

            @Valid @RequestBody AssignTicketRequest request

    ) {

        return success(
                ticketService.assignTicket(
                        currentUser.getUserId(),
                        ticketId,
                        request
                )
        );
    }


    @PutMapping("/{ticketId}/status")
    public ResponseEntity<TicketResponse> updateTicketStatus(

            @PathVariable Long ticketId,

            @Valid @RequestBody UpdateTicketStatusRequest request

    ) {

        return success(
                ticketService.updateTicketStatus(
                        currentUser.getUserId(),
                        ticketId,
                        request
                )
        );
    }


    @DeleteMapping("/{ticketId}")
    public ResponseEntity<Void> deleteTicket(

            @PathVariable Long ticketId

    ) {

        ticketService.deleteTicket(
                currentUser.getUserId(),
                ticketId
        );

        return ResponseEntity.noContent().build();
    }


    @GetMapping("/archived")
    public ResponseEntity<PageResponse<TicketResponse>>
    getArchivedTickets(

            @PageableDefault(size = 10)
            Pageable pageable

    ) {

        return success(
                ticketService.getArchivedTickets(
                        currentUser.getUserId(),
                        pageable
                )
        );
    }

    @GetMapping("/status")
    public ResponseEntity<PageResponse<TicketResponse>>
    getTicketsByStatus(

            @RequestParam TicketStatus status,

            @PageableDefault(size = 10)
            Pageable pageable

    ) {

        return success(
                ticketService.getTicketsByStatus(
                        currentUser.getUserId(),
                        status,
                        pageable
                )
        );
    }


    @GetMapping("/priority")
    public ResponseEntity<PageResponse<TicketResponse>>
    getTicketsByPriority(

            @RequestParam Priority priority,

            @PageableDefault(size = 10)
            Pageable pageable

    ) {

        return success(
                ticketService.getTicketsByPriority(
                        currentUser.getUserId(),
                        priority,
                        pageable
                )
        );
    }


    @GetMapping("/department")
    public ResponseEntity<PageResponse<TicketResponse>>
    getTicketsByDepartment(

            @RequestParam Long departmentId,

            @PageableDefault(size = 10)
            Pageable pageable

    ) {

        return success(
                ticketService.getTicketsByDepartment(
                        currentUser.getUserId(),
                        departmentId,
                        pageable
                )
        );
    }


    @GetMapping("/requires-review")
    public ResponseEntity<PageResponse<TicketResponse>>
    getTicketsRequiringReview(

            @PageableDefault(size = 10)
            Pageable pageable

    ) {

        return success(
                ticketService.getTicketsRequiringReview(
                        currentUser.getUserId(),
                        pageable
                )
        );
    }

    @GetMapping("/search")
    public ResponseEntity<PageResponse<TicketResponse>>
    searchAllTickets(

            @RequestParam String keyword,

            @PageableDefault(size = 10)
            Pageable pageable

    ) {

        return success(
                ticketService.searchAllTickets(
                        currentUser.getUserId(),
                        keyword,
                        pageable
                )
        );
    }

    private <T> ResponseEntity<T> success(T data) {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(data);
    }
}