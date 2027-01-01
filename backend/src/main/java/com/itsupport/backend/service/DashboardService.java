package com.itsupport.backend.service;

import com.itsupport.backend.dto.response.AdminDashboardResponse;
import com.itsupport.backend.dto.response.UserDashboardResponse;
import com.itsupport.backend.dto.response.TicketResponse;
import com.itsupport.backend.dto.response.TicketHistoryResponse;
import com.itsupport.backend.entity.User;
import com.itsupport.backend.entity.enums.Role;
import com.itsupport.backend.entity.enums.Priority;
import com.itsupport.backend.entity.enums.TicketStatus;
import com.itsupport.backend.entity.enums.TicketType;
import com.itsupport.backend.repository.UserRepository;
import com.itsupport.backend.repository.TicketRepository;
import com.itsupport.backend.repository.DepartmentRepository;
import com.itsupport.backend.repository.CategoryRepository;
import com.itsupport.backend.repository.TicketHistoryRepository;
import com.itsupport.backend.mapper.TicketMapper;
import com.itsupport.backend.mapper.TicketHistoryMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final DepartmentRepository departmentRepository;
    private final CategoryRepository categoryRepository;
    private final TicketHistoryRepository ticketHistoryRepository;
    private final TicketMapper ticketMapper;
    private final TicketHistoryMapper ticketHistoryMapper;
    private final UserService userService;



    @PreAuthorize(
            "hasRole('ADMIN') and " +
                    "#p0 != null and authentication.name == #p0.toString()"
    )
    public AdminDashboardResponse getAdminDashboard(
            Long adminId
    ) {

        userService.requireAdmin(adminId);

        long totalUsers =
                userRepository.countByRole(Role.USER);

        long totalAdmins =
                userRepository.countByRole(Role.ADMIN);

        long activeAccounts =
                userRepository.countByActiveTrue();

        long inactiveAccounts =
                userRepository.countByActiveFalse();

        long totalDepartments =
                departmentRepository.count();

        long supportDepartments =
                departmentRepository
                        .countBySupportDepartmentTrueAndActiveTrue();

        long totalCategories =
                categoryRepository.count();

        Map<String, Long> statusCounts =
                initializeEnumCounts(TicketStatus.values());

        addCounts(
                statusCounts,
                ticketRepository.countTicketsByStatus(),
                "UNKNOWN"
        );

        long totalTickets = statusCounts.values()
                .stream()
                .mapToLong(Long::longValue)
                .sum();

        long archivedTickets =
                ticketRepository.countByArchivedTrue();

        Map<String, Long> priorityCounts =
                initializeEnumCounts(Priority.values());

        addCounts(
                priorityCounts,
                ticketRepository.countTicketsByPriority(),
                "UNKNOWN"
        );

        Map<String, Long> typeCounts =
                initializeEnumCounts(TicketType.values());

        addCounts(
                typeCounts,
                ticketRepository.countTicketsByType(),
                "UNKNOWN"
        );

        long mlProcessedTickets =
                ticketRepository
                        .countByMlProcessedTrueAndArchivedFalse();

        long mlUnprocessedTickets =
                totalTickets - mlProcessedTickets;

        long reviewRequiredTickets =
                ticketRepository
                        .countByRequiresReviewTrueAndArchivedFalse();

        long manuallyOverriddenTickets =
                ticketRepository
                        .countByManuallyOverriddenTrueAndArchivedFalse();

        long processedAndOverriddenTickets =
                ticketRepository
                        .countByMlProcessedTrueAndManuallyOverriddenTrueAndArchivedFalse();

        double mlProcessingRate = calculatePercentage(
                mlProcessedTickets,
                totalTickets
        );

        double mlOverrideRate = calculatePercentage(
                processedAndOverriddenTickets,
                mlProcessedTickets
        );

        long resolvedTickets = getCount(
                statusCounts,
                "RESOLVED"
        );

        long closedTickets = getCount(
                statusCounts,
                "CLOSED"
        );

        double resolutionRate = calculatePercentage(
                resolvedTickets + closedTickets,
                totalTickets
        );

        Number averageResolutionTime =
                ticketRepository.getAverageResolutionTimeHours();

        Double averageResolutionTimeHours =
                averageResolutionTime == null
                        ? null
                        : round(averageResolutionTime.doubleValue());

        Map<String, Long> departmentCounts =
                convertToMap(
                        ticketRepository.countTicketsByDepartment(),
                        "Unassigned"
                );

        Map<String, Long> categoryCounts =
                convertToMap(
                        ticketRepository.countTicketsByCategory(),
                        "Uncategorized"
                );

        List<TicketResponse> recentTickets =
                ticketRepository.findByArchivedFalse(
                                recentPage()
                        )
                        .map(ticketMapper::toResponse)
                        .getContent();
        List<TicketHistoryResponse> recentActivities =
                ticketHistoryRepository.findAll(

                                PageRequest.of(
                                        0,
                                        10,
                                        Sort.by(
                                                Sort.Direction.DESC,
                                                "id"
                                        )
                                )

                        )
                        .map(ticketHistoryMapper::toResponse)
                        .getContent();

        return AdminDashboardResponse.builder()

                .totalUsers(totalUsers)
                .totalAdmins(totalAdmins)
                .activeAccounts(activeAccounts)
                .inactiveAccounts(inactiveAccounts)
                .totalDepartments(totalDepartments)
                .supportDepartments(supportDepartments)
                .totalCategories(totalCategories)
                .totalTickets(totalTickets)
                .pendingTickets(
                        getCount(statusCounts, "PENDING")
                )
                .assignedTickets(
                        getCount(statusCounts, "ASSIGNED")
                )
                .inProgressTickets(
                        getCount(statusCounts, "IN_PROGRESS")
                )
                .resolvedTickets(resolvedTickets)
                .closedTickets(closedTickets)

                .reopenedTickets(
                        getCount(statusCounts, "REOPENED")
                )

                .archivedTickets(archivedTickets)

                .criticalTickets(
                        getCount(priorityCounts, "CRITICAL")
                )

                .highPriorityTickets(
                        getCount(priorityCounts, "HIGH")
                )

                .mediumPriorityTickets(
                        getCount(priorityCounts, "MEDIUM")
                )

                .lowPriorityTickets(
                        getCount(priorityCounts, "LOW")
                )

                .incidentTickets(
                        getCount(typeCounts, "INCIDENT")
                )

                .serviceRequestTickets(
                        getCount(typeCounts, "SERVICE_REQUEST")
                )

                .unknownTypeTickets(
                        getCount(typeCounts, "UNKNOWN")
                )

                .mlProcessedTickets(mlProcessedTickets)
                .mlUnprocessedTickets(mlUnprocessedTickets)
                .reviewRequiredTickets(reviewRequiredTickets)
                .manuallyOverriddenTickets(manuallyOverriddenTickets)

                .mlProcessingRate(mlProcessingRate)
                .mlOverrideRate(mlOverrideRate)

                .resolutionRate(resolutionRate)

                .averageResolutionTimeHours(
                        averageResolutionTimeHours
                )

                .ticketsByStatus(statusCounts)
                .ticketsByPriority(priorityCounts)
                .ticketsByDepartment(departmentCounts)
                .ticketsByCategory(categoryCounts)
                .ticketsByType(typeCounts)
                .ticketsByDate(getDateStatistics())

                .recentTickets(recentTickets)
                .recentActivities(recentActivities)

                .build();
    }

    @PreAuthorize(
            "hasRole('USER') and " +
                    "#p0 != null and authentication.name == #p0.toString()"
    )
    public UserDashboardResponse getUserDashboard(
            Long userId
    ) {

        User user = userService.getActiveUser(userId);

        Map<String, Long> statusCounts =
                initializeEnumCounts(TicketStatus.values());

        Map<String, Long> priorityCounts =
                initializeEnumCounts(Priority.values());

        long totalTickets = 0;

        List<Object[]> statistics =
                ticketRepository
                        .getUserDashboardStatistics(userId);

        for (Object[] row : statistics) {

            String status = getLabel(
                    row[0],
                    "UNKNOWN"
            );

            String priority = getLabel(
                    row[1],
                    "UNKNOWN"
            );

            long count = ((Number) row[2]).longValue();

            statusCounts.merge(
                    status,
                    count,
                    Long::sum
            );

            priorityCounts.merge(
                    priority,
                    count,
                    Long::sum
            );

            totalTickets += count;
        }

        long reviewRequiredTickets =
                ticketRepository
                        .countByUser_IdAndRequiresReviewTrueAndArchivedFalse(
                                userId
                        );

        List<TicketResponse> recentTickets =
                ticketRepository
                        .findByUser_IdAndArchivedFalse(
                                userId,
                                recentPage()
                        )
                        .map(ticketMapper::toUserResponse)
                        .getContent();

        return UserDashboardResponse.builder()

                .userId(user.getId())

                .userName(
                        user.getFirstName() + " "
                                + user.getLastName()
                )

                .totalTickets(totalTickets)

                .pendingTickets(
                        getCount(statusCounts, "PENDING")
                )

                .assignedTickets(
                        getCount(statusCounts, "ASSIGNED")
                )

                .inProgressTickets(
                        getCount(statusCounts, "IN_PROGRESS")
                )

                .resolvedTickets(
                        getCount(statusCounts, "RESOLVED")
                )

                .closedTickets(
                        getCount(statusCounts, "CLOSED")
                )

                .reopenedTickets(
                        getCount(statusCounts, "REOPENED")
                )

                .criticalTickets(
                        getCount(priorityCounts, "CRITICAL")
                )

                .highPriorityTickets(
                        getCount(priorityCounts, "HIGH")
                )

                .mediumPriorityTickets(
                        getCount(priorityCounts, "MEDIUM")
                )

                .lowPriorityTickets(
                        getCount(priorityCounts, "LOW")
                )

                .reviewRequiredTickets(
                        reviewRequiredTickets
                )

                .ticketsByStatus(statusCounts)
                .ticketsByPriority(priorityCounts)

                .recentTickets(recentTickets)

                .build();
    }

    private Map<String, Long> getDateStatistics() {

        LocalDate today = LocalDate.now();

        LocalDate startDate = today.minusDays(29);

        Map<String, Long> dateCounts =
                new LinkedHashMap<>();

        for (int i = 0; i < 30; i++) {

            dateCounts.put(
                    startDate.plusDays(i).toString(),
                    0L
            );
        }

        List<Object[]> rows =
                ticketRepository.countTicketsByDate(
                        startDate.atStartOfDay(),
                        today.plusDays(1).atStartOfDay()
                );

        addCounts(dateCounts, rows, "UNKNOWN");

        return dateCounts;
    }

    private PageRequest recentPage() {

        return PageRequest.of(
                0,
                10,
                Sort.by(
                        Sort.Direction.DESC,
                        "createdAt",
                        "id"
                )
        );
    }

    private Map<String, Long> initializeEnumCounts(
            Enum<?>[] values
    ) {

        Map<String, Long> counts =
                new LinkedHashMap<>();

        for (Enum<?> value : values) {

            counts.put(value.name(), 0L);
        }

        return counts;
    }

    private Map<String, Long> convertToMap(
            List<Object[]> rows,
            String fallback
    ) {

        Map<String, Long> result =
                new LinkedHashMap<>();

        addCounts(result, rows, fallback);

        return result;
    }

    private void addCounts(
            Map<String, Long> result,
            List<Object[]> rows,
            String fallback
    ) {

        for (Object[] row : rows) {

            String label = getLabel(
                    row[0],
                    fallback
            );

            long count =
                    ((Number) row[1]).longValue();

            result.merge(
                    label,
                    count,
                    Long::sum
            );
        }
    }

    private String getLabel(
            Object value,
            String fallback
    ) {

        if (value == null) {

            return fallback;
        }

        if (value instanceof Enum<?> enumValue) {

            return enumValue.name();
        }

        return value.toString();
    }

    private long getCount(
            Map<String, Long> counts,
            String key
    ) {

        return counts.getOrDefault(key, 0L);
    }

    private double calculatePercentage(
            long numerator,
            long denominator
    ) {

        if (denominator <= 0) {

            return 0.0;
        }

        return round(
                numerator * 100.0 / denominator
        );
    }

    private double round(double value) {

        return Math.round(value * 100.0) / 100.0;
    }
}