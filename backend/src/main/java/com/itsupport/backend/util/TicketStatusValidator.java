
package com.itsupport.backend.util;

import com.itsupport.backend.entity.enums.TicketStatus;
import com.itsupport.backend.exception.BadRequestException;
import com.itsupport.backend.exception.InvalidTicketStatusException;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
public class TicketStatusValidator {

    private static final Map<TicketStatus, Set<TicketStatus>>
            ALLOWED_TRANSITIONS = Map.of(

            TicketStatus.PENDING,
            Set.of(TicketStatus.ASSIGNED),

            TicketStatus.ASSIGNED,
            Set.of(TicketStatus.IN_PROGRESS),

            TicketStatus.IN_PROGRESS,
            Set.of(TicketStatus.RESOLVED),

            TicketStatus.RESOLVED,
            Set.of(
                    TicketStatus.CLOSED,
                    TicketStatus.REOPENED
            ),

            TicketStatus.CLOSED,
            Set.of(TicketStatus.REOPENED),

            TicketStatus.REOPENED,
            Set.of(
                    TicketStatus.ASSIGNED,
                    TicketStatus.IN_PROGRESS
            )
    );

    public boolean isValidTransition(
            TicketStatus currentStatus,
            TicketStatus requestedStatus
    ) {

        if (currentStatus == null ||
                requestedStatus == null) {

            return false;
        }

        return ALLOWED_TRANSITIONS
                .getOrDefault(currentStatus, Set.of())
                .contains(requestedStatus);
    }


    public void validateTransition(
            TicketStatus currentStatus,
            TicketStatus requestedStatus
    ) {

        if (currentStatus == null ||
                requestedStatus == null) {

            throw new BadRequestException(
                    "Current and requested status are required"
            );
        }

        if (!isValidTransition(
                currentStatus,
                requestedStatus
        )) {

            throw new InvalidTicketStatusException(
                    currentStatus,
                    requestedStatus
            );
        }
    }


    public Set<TicketStatus> getAllowedTransitions(
            TicketStatus currentStatus
    ) {

        if (currentStatus == null) {

            return Set.of();
        }

        return ALLOWED_TRANSITIONS.getOrDefault(
                currentStatus,
                Set.of()
        );
    }


    public boolean canUserEdit(TicketStatus status) {

        return status == TicketStatus.PENDING;
    }


    public boolean canUserDelete(TicketStatus status) {

        return status == TicketStatus.PENDING;
    }


    public boolean canAssign(TicketStatus status) {

        return status == TicketStatus.PENDING ||
                status == TicketStatus.REOPENED;
    }


    public boolean canReassign(TicketStatus status) {

        return status == TicketStatus.ASSIGNED ||
                status == TicketStatus.IN_PROGRESS;
    }


    public boolean canReopen(TicketStatus status) {

        return status == TicketStatus.RESOLVED ||
                status == TicketStatus.CLOSED;
    }


    public boolean isCompleted(TicketStatus status) {

        return status == TicketStatus.RESOLVED ||
                status == TicketStatus.CLOSED;
    }
}
