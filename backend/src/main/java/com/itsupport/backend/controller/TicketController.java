package com.itsupport.backend.controller;

import com.itsupport.backend.dto.request.CreateTicketRequest;
import com.itsupport.backend.dto.request.UpdateTicketRequest;

import com.itsupport.backend.dto.response.PageResponse;
import com.itsupport.backend.dto.response.TicketResponse;

import com.itsupport.backend.entity.enums.TicketStatus;

import com.itsupport.backend.security.CurrentUser;
import com.itsupport.backend.service.TicketService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    private final CurrentUser currentUser;

    @PostMapping
    public ResponseEntity<TicketResponse> createTicket(

            @Valid @RequestBody CreateTicketRequest request

    ) {

        TicketResponse response =
                ticketService.createTicket(

                        currentUser.getUserId(),

                        request
                );

        return ResponseEntity

                .status(HttpStatus.CREATED)

                .cacheControl(CacheControl.noStore())

                .body(response);
    }

    @GetMapping
    public ResponseEntity<PageResponse<TicketResponse>>
    getMyTickets(

            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable

    ) {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(
                        ticketService.getMyTickets(

                                currentUser.getUserId(),

                                pageable
                        )
                );
    }


    @GetMapping("/{ticketId}")
    public ResponseEntity<TicketResponse> getMyTicketById(

            @PathVariable Long ticketId

    ) {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(
                        ticketService.getMyTicketById(

                                currentUser.getUserId(),

                                ticketId
                        )
                );
    }


    @PutMapping("/{ticketId}")
    public ResponseEntity<TicketResponse> updateMyTicket(

            @PathVariable Long ticketId,

            @Valid @RequestBody UpdateTicketRequest request

    ) {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(
                        ticketService.updateMyTicket(

                                currentUser.getUserId(),

                                ticketId,

                                request
                        )
                );
    }


    @DeleteMapping("/{ticketId}")
    public ResponseEntity<Void> deleteMyTicket(

            @PathVariable Long ticketId

    ) {

        ticketService.deleteMyTicket(

                currentUser.getUserId(),

                ticketId
        );

        return ResponseEntity.noContent().build();
    }


    @GetMapping("/status")
    public ResponseEntity<PageResponse<TicketResponse>>
    getMyTicketsByStatus(

            @RequestParam TicketStatus status,

            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable

    ) {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(
                        ticketService.getMyTicketsByStatus(

                                currentUser.getUserId(),

                                status,

                                pageable
                        )
                );
    }


    @GetMapping("/search")
    public ResponseEntity<PageResponse<TicketResponse>>
    searchMyTickets(

            @RequestParam String keyword,

            @PageableDefault(
                    size = 10,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            )
            Pageable pageable

    ) {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(
                        ticketService.searchMyTickets(

                                currentUser.getUserId(),

                                keyword,

                                pageable
                        )
                );
    }
}