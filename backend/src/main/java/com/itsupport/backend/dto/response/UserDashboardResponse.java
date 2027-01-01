package com.itsupport.backend.dto.response;

import lombok.*;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDashboardResponse {

    private Long userId;

    private String userName;

    private long totalTickets;

    private long pendingTickets;

    private long assignedTickets;

    private long inProgressTickets;

    private long resolvedTickets;

    private long closedTickets;

    private long reopenedTickets;

    private long criticalTickets;

    private long highPriorityTickets;

    private long mediumPriorityTickets;

    private long lowPriorityTickets;

    private long reviewRequiredTickets;

    private Map<String, Long> ticketsByStatus;

    private Map<String, Long> ticketsByPriority;

    private List<TicketResponse> recentTickets;
}
