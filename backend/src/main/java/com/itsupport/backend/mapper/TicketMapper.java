
package com.itsupport.backend.mapper;

import com.itsupport.backend.entity.Ticket;
import com.itsupport.backend.entity.User;
import com.itsupport.backend.dto.response.TicketResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TicketMapper {

    private final CategoryMapper categoryMapper;
    private final DepartmentMapper departmentMapper;

    public TicketResponse toResponse(Ticket ticket) {

        if (ticket == null) {
            return null;
        }

        User owner = ticket.getUser();
        User assignedAdmin = ticket.getAssignedAdmin();
        User reviewedBy = ticket.getReviewedBy();

        return TicketResponse.builder()

                .id(ticket.getId())
                .ticketNumber(ticket.getTicketNumber())
                .title(ticket.getTitle())
                .description(ticket.getDescription())
                .userId(
                        owner != null ? owner.getId() : null
                )
                .employeeId(
                        owner != null ? owner.getEmployeeId() : null
                )
                .userName(
                        owner != null ? owner.getFullName() : null
                )
                .category(
                        categoryMapper.toResponse(
                                ticket.getCategory()
                        )
                )
                .department(
                        departmentMapper.toResponse(
                                ticket.getDepartment()
                        )
                )

                .assignedAdminId(
                        assignedAdmin != null
                                ? assignedAdmin.getId()
                                : null
                )
                .assignedAdminName(
                        assignedAdmin != null
                                ? assignedAdmin.getFullName()
                                : null
                )

                .predictedCategoryId(
                        ticket.getPredictedCategoryId()
                )
                .predictedCategoryName(
                        ticket.getPredictedCategoryName()
                )
                .predictedDepartment(
                        ticket.getPredictedDepartment()
                )
                .predictedUrgencyId(
                        ticket.getPredictedUrgencyId()
                )
                .predictedUrgency(
                        ticket.getPredictedUrgency()
                )
                .predictedImpactId(
                        ticket.getPredictedImpactId()
                )
                .predictedImpact(
                        ticket.getPredictedImpact()
                )
                .predictedPriorityId(
                        ticket.getPredictedPriorityId()
                )
                .predictedPriority(
                        ticket.getPredictedPriority()
                )
                .predictedTicketType(
                        ticket.getPredictedTicketType()
                )
                .predictedAt(ticket.getPredictedAt())

                .urgencyId(ticket.getUrgencyId())
                .urgency(ticket.getUrgency())

                .impactId(ticket.getImpactId())
                .impact(ticket.getImpact())

                .priorityId(ticket.getPriorityId())
                .priority(ticket.getPriority())

                .ticketType(ticket.getTicketType())
                .status(ticket.getStatus())

                .mlProcessed(ticket.isMlProcessed())
                .requiresReview(ticket.isRequiresReview())
                .manuallyOverridden(
                        ticket.isManuallyOverridden()
                )

                .reviewedById(
                        reviewedBy != null
                                ? reviewedBy.getId()
                                : null
                )
                .reviewedByName(
                        reviewedBy != null
                                ? reviewedBy.getFullName()
                                : null
                )

                .reviewedAt(ticket.getReviewedAt())
                .reviewRemarks(ticket.getReviewRemarks())

                .resolutionNotes(ticket.getResolutionNotes())
                .attachmentUrl(ticket.getAttachmentUrl())

                .assignedAt(ticket.getAssignedAt())
                .resolvedAt(ticket.getResolvedAt())
                .closedAt(ticket.getClosedAt())

                .archived(ticket.isArchived())
                .archivedAt(ticket.getArchivedAt())


                .createdAt(ticket.getCreatedAt())
                .updatedAt(ticket.getUpdatedAt())

                .build();
    }


    public TicketResponse toUserResponse(Ticket ticket) {

        TicketResponse response = toResponse(ticket);

        if (response != null) {
            
            response.setReviewRemarks(null);
            response.setReviewedById(null);
            response.setReviewedByName(null);
        }

        return response;
    }
}
