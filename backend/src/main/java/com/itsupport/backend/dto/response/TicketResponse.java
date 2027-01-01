package com.itsupport.backend.dto.response;

import com.itsupport.backend.entity.enums.Priority;
import com.itsupport.backend.entity.enums.TicketStatus;
import com.itsupport.backend.entity.enums.TicketType;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketResponse {

    private Long id;

    private String ticketNumber;

    private String title;

    private String description;

    private Long userId;

    private String employeeId;

    private String userName;

    private CategoryResponse category;

    private DepartmentResponse department;

    private Long assignedAdminId;

    private String assignedAdminName;

    private Integer predictedCategoryId;

    private String predictedCategoryName;

    private String predictedDepartment;

    private Integer predictedUrgencyId;

    private String predictedUrgency;

    private Integer predictedImpactId;

    private String predictedImpact;

    private Integer predictedPriorityId;

    private Priority predictedPriority;

    private TicketType predictedTicketType;

    private LocalDateTime predictedAt;

    private Integer urgencyId;

    private String urgency;

    private Integer impactId;

    private String impact;

    private Integer priorityId;

    private Priority priority;

    private TicketType ticketType;

    private TicketStatus status;

    private boolean mlProcessed;

    private boolean requiresReview;

    private boolean manuallyOverridden;

    private Long reviewedById;

    private String reviewedByName;

    private LocalDateTime reviewedAt;

    private String reviewRemarks;

    private String resolutionNotes;

    private String attachmentUrl;

    private LocalDateTime assignedAt;

    private LocalDateTime resolvedAt;

    private LocalDateTime closedAt;

    private boolean archived;

    private LocalDateTime archivedAt;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
