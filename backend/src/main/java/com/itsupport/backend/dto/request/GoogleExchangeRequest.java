package com.itsupport.backend.dto.request;

import jakarta.validation.constraints.Size;

public record GoogleExchangeRequest(

        @Size(max = 72)
        String password

) {

    @Override
    public String toString() {

        return "GoogleExchangeRequest[password=REDACTED]";
    }
}