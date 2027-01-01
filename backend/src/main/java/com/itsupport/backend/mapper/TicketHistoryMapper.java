
package com.itsupport.backend.mapper;

import com.itsupport.backend.entity.TicketHistory;
import com.itsupport.backend.entity.User;
import com.itsupport.backend.dto.response.TicketHistoryResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TicketHistoryMapper {

    public TicketHistoryResponse toResponse(
            TicketHistory history
    ) {

        if (history == null) {
            return null;
        }

        User performedBy = history.getPerformedBy();

        return TicketHistoryResponse.builder()

                .id(history.getId())

                .ticketId(
                        history.getTicket() != null
                                ? history.getTicket().getId()
                                : null
                )
                .ticketNumber(
                        history.getTicket() != null
                                ? history.getTicket().getTicketNumber()
                                : null
                )
                .performedById(
                        performedBy != null
                                ? performedBy.getId()
                                : null
                )
                .performedByName(
                        performedBy != null
                                ? performedBy.getFullName()
                                : history.isSystemGenerated()
                                ? "System"
                                : null
                )
                .action(history.getAction())
                .fieldName(history.getFieldName())
                .oldValue(history.getOldValue())
                .newValue(history.getNewValue())
                .remarks(history.getRemarks())
                .systemGenerated(history.isSystemGenerated())
                .createdAt(history.getCreatedAt())

                .build();
    }

    public TicketHistoryResponse toUserResponse(
            TicketHistory history
    ) {

        TicketHistoryResponse response = toResponse(history);

        if (response != null) {

            response.setRemarks(null);
            response.setPerformedById(null);
            response.setOldValue(null);
            response.setNewValue(null);
            response.setFieldName(null);
        }

        return response;
    }
}
