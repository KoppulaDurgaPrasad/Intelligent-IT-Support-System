package com.itsupport.backend.dto.request;

import jakarta.validation.constraints.*;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateTicketRequest {

    @NotBlank(message = "Ticket title is required")
    @Size(min = 5, max = 300)
    private String title;

    @NotBlank(message = "Description is required")
    @Size(min = 10, max = 10000)
    private String description;

    @Size(max = 500)
    private String attachmentUrl;
}
