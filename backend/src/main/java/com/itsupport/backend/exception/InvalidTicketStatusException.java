
package com.itsupport.backend.exception;

import com.itsupport.backend.entity.enums.TicketStatus;

public class InvalidTicketStatusException
        extends RuntimeException {

    public InvalidTicketStatusException(String message) {
        super(message);
    }

    public InvalidTicketStatusException(
            TicketStatus currentStatus,
            TicketStatus requestedStatus
    ) {
        super(String.format(
                "Cannot change ticket status from %s to %s",
                currentStatus,
                requestedStatus
        ));
    }
}
