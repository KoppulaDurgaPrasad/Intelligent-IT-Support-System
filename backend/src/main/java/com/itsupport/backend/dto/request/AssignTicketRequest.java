package com.itsupport.backend.dto.request;

import jakarta.validation.constraints.*;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignTicketRequest {

    @NotNull(message = "Department ID is required")
    @Positive
    private Long departmentId;

    @NotNull(message = "Admin ID is required")
    @Positive
    private Long adminId;

    @Size(max = 2000)
    private String remarks;
}
