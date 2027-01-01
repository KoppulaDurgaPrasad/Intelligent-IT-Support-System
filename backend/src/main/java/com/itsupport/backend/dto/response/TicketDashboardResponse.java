package com.itsupport.backend.dto.response;

import java.util.List;
import java.util.Map;

public record TicketDashboardResponse(

        long totalTickets,

        Map<String, Long> statusCounts,

        Map<String, Long> priorityCounts,

        List<DepartmentCount> departmentCounts

) {

    public record DepartmentCount(

            Long departmentId,

            String departmentName,

            long count

    ) {
    }
}