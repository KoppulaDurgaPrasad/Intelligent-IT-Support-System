package com.itsupport.backend.dto.response;

import com.itsupport.backend.entity.enums.HistoryAction;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketHistoryResponse {

    private Long id;

    private Long ticketId;

    private String ticketNumber;

    private Long performedById;

    private String performedByName;

    private HistoryAction action;

    private String fieldName;

    private String oldValue;

    private String newValue;

    private String remarks;

    private boolean systemGenerated;

    private LocalDateTime createdAt;
}
