package com.itsupport.backend.dto.response;

import lombok.*;

import java.util.List;
import java.util.Map;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminDashboardResponse {

    private long totalUsers;

    private long totalAdmins;

    private long activeAccounts;

    private long inactiveAccounts;

    private long totalDepartments;

    private long supportDepartments;

    private long totalCategories;

    private long totalTickets;

    private long pendingTickets;

    private long assignedTickets;

    private long inProgressTickets;

    private long resolvedTickets;

    private long closedTickets;

    private long reopenedTickets;

    private long archivedTickets;

    private long criticalTickets;

    private long highPriorityTickets;

    private long mediumPriorityTickets;

    private long lowPriorityTickets;

    private long incidentTickets;

    private long serviceRequestTickets;

    private long unknownTypeTickets;

    private long mlProcessedTickets;

    private long mlUnprocessedTickets;

    private long reviewRequiredTickets;

    private long manuallyOverriddenTickets;

    private double mlProcessingRate;

    private double mlOverrideRate;

    private double resolutionRate;

    private Double averageResolutionTimeHours;

    private Map<String, Long> ticketsByStatus;

    private Map<String, Long> ticketsByPriority;

    private Map<String, Long> ticketsByDepartment;

    private Map<String, Long> ticketsByCategory;

    private Map<String, Long> ticketsByType;

    private Map<String, Long> ticketsByDate;

    private List<TicketResponse> recentTickets;

    private List<TicketHistoryResponse> recentActivities;
}


