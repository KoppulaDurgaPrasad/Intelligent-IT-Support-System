package com.itsupport.backend.dto.request;

import com.itsupport.backend.entity.enums.Priority;
import com.itsupport.backend.entity.enums.TicketType;

import jakarta.validation.constraints.*;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewTicketRequest {

    @NotNull(message = "Category ID is required")
    @Positive
    private Long categoryId;

    @NotNull(message = "Urgency ID is required")
    @Min(0)
    @Max(3)
    private Integer urgencyId;

    @NotNull(message = "Impact ID is required")
    @Min(0)
    @Max(4)
    private Integer impactId;

    @NotNull(message = "Priority is required")
    private Priority priority;

    @NotNull(message = "Ticket type is required")
    private TicketType ticketType;

    @NotBlank(message = "Review remarks are required")
    @Size(max = 5000)
    private String reviewRemarks;
}
