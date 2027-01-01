package com.itsupport.backend.dto.request;

import com.itsupport.backend.entity.enums.TicketStatus;
import jakarta.validation.constraints.*;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTicketStatusRequest {

    @NotNull(message = "Ticket status is required")
    private TicketStatus status;

    @Size(max = 5000)
    private String resolutionNotes;

    @Size(max = 2000)
    private String remarks;
}
