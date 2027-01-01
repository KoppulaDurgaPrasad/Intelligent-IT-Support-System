package com.itsupport.backend.dto.request;

import jakarta.validation.constraints.NotNull;

public record AccountStatusRequest(

        @NotNull(message = "Account status is required")
        Boolean active

) {
}