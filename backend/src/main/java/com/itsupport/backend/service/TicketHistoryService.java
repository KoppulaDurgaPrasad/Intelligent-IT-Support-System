
package com.itsupport.backend.service;

import com.itsupport.backend.dto.response.PageResponse;
import com.itsupport.backend.dto.response.TicketHistoryResponse;
import com.itsupport.backend.entity.Ticket;
import com.itsupport.backend.entity.TicketHistory;
import com.itsupport.backend.entity.User;
import com.itsupport.backend.entity.enums.HistoryAction;
import com.itsupport.backend.entity.enums.Role;
import com.itsupport.backend.exception.BadRequestException;
import com.itsupport.backend.exception.ForbiddenException;
import com.itsupport.backend.exception.ResourceNotFoundException;
import com.itsupport.backend.exception.UnauthorizedException;
import com.itsupport.backend.mapper.TicketHistoryMapper;
import com.itsupport.backend.repository.TicketHistoryRepository;
import com.itsupport.backend.repository.TicketRepository;
import com.itsupport.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class TicketHistoryService {

    private final TicketHistoryRepository historyRepository;

    private final TicketRepository ticketRepository;

    private final UserRepository userRepository;

    private final TicketHistoryMapper historyMapper;


    @Transactional(propagation = Propagation.MANDATORY)
    public void recordAction(
            Ticket ticket,
            User performedBy,
            HistoryAction action,
            String fieldName,
            String oldValue,
            String newValue,
            String remarks
    ) {

        if (performedBy == null ||
                performedBy.getId() == null) {

            throw new BadRequestException(
                    "Activity performer is required"
            );
        }

        saveHistory(
                ticket,
                performedBy,
                action,
                fieldName,
                oldValue,
                newValue,
                remarks,
                false
        );
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void recordSystemAction(
            Ticket ticket,
            HistoryAction action,
            String fieldName,
            String oldValue,
            String newValue,
            String remarks
    ) {

        saveHistory(
                ticket,
                null,
                action,
                fieldName,
                oldValue,
                newValue,
                remarks,
                true
        );
    }

    private void saveHistory(
            Ticket ticket,
            User performedBy,
            HistoryAction action,
            String fieldName,
            String oldValue,
            String newValue,
            String remarks,
            boolean systemGenerated
    ) {

        if (ticket == null || ticket.getId() == null) {

            throw new BadRequestException(
                    "Ticket must be saved before recording history"
            );
        }

        if (action == null) {

            throw new BadRequestException(
                    "History action is required"
            );
        }

        TicketHistory history = TicketHistory.builder()
                .ticket(ticket)
                .performedBy(performedBy)
                .action(action)
                .fieldName(fieldName)
                .oldValue(oldValue)
                .newValue(newValue)
                .remarks(remarks)
                .systemGenerated(systemGenerated)
                .build();

        historyRepository.save(history);

        log.debug(
                "Ticket history recorded. Ticket ID: {}, Action: {}",
                ticket.getId(),
                action
        );
    }


    @PreAuthorize(
            "hasRole('USER') and " +
                    "#p1 != null and authentication.name == #p1.toString()"
    )
    public PageResponse<TicketHistoryResponse> getUserTicketHistory(
            Long ticketId,
            Long authenticatedUserId,
            Pageable pageable
    ) {

        getActiveUser(authenticatedUserId);

        ticketRepository
                .findByIdAndUser_IdAndArchivedFalse(
                        ticketId,
                        authenticatedUserId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Ticket", "id", ticketId
                        )
                );

        Page<TicketHistoryResponse> history =
                historyRepository
                        .findByTicket_IdAndTicket_User_Id(
                                ticketId,
                                authenticatedUserId,
                                normalizePageable(pageable)
                        )
                        .map(historyMapper::toUserResponse);

        return PageResponse.from(history);
    }


    @PreAuthorize(
            "hasRole('ADMIN') and " +
                    "#p1 != null and authentication.name == #p1.toString()"
    )
    public PageResponse<TicketHistoryResponse> getAdminTicketHistory(
            Long ticketId,
            Long authenticatedAdminId,
            Pageable pageable
    ) {

        requireAdmin(authenticatedAdminId);

        if (!ticketRepository.existsById(ticketId)) {

            throw new ResourceNotFoundException(
                    "Ticket", "id", ticketId
            );
        }

        Page<TicketHistoryResponse> history =
                historyRepository
                        .findByTicket_Id(
                                ticketId,
                                normalizePageable(pageable)
                        )
                        .map(historyMapper::toResponse);

        return PageResponse.from(history);
    }


    @PreAuthorize(
            "hasRole('ADMIN') and " +
                    "#p0 != null and authentication.name == #p0.toString()"
    )
    public List<TicketHistoryResponse> getRecentActivities(
            Long authenticatedAdminId,
            int limit
    ) {

        requireAdmin(authenticatedAdminId);

        int safeLimit = Math.max(
                1,
                Math.min(limit, 100)
        );

        Pageable pageable = PageRequest.of(
                0,
                safeLimit,
                historySort()
        );

        return historyRepository.findAll(pageable)
                .stream()
                .map(historyMapper::toResponse)
                .toList();
    }


    public String predictionSnapshot(Ticket ticket) {

        if (ticket == null ||
                !ticket.isMlProcessed()) {

            return "No ML prediction";
        }

        return String.format(
                "Category ID: %s, Urgency ID: %s, "
                        + "Impact ID: %s, Priority: %s, Ticket Type: %s",

                ticket.getPredictedCategoryId(),
                ticket.getPredictedUrgencyId(),
                ticket.getPredictedImpactId(),
                ticket.getPredictedPriority(),
                ticket.getPredictedTicketType()
        );
    }


    private User getActiveUser(Long userId) {

        if (userId == null) {

            throw new UnauthorizedException(
                    "Authentication is required"
            );
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new UnauthorizedException(
                                "Invalid user account"
                        )
                );

        if (!user.isActive()) {

            throw new ForbiddenException(
                    "User account is inactive"
            );
        }

        return user;
    }

    private void requireAdmin(Long adminId) {

        User admin = getActiveUser(adminId);

        if (admin.getRole() != Role.ADMIN) {

            throw new ForbiddenException(
                    "Administrator access is required"
            );
        }
    }

    private Pageable normalizePageable(
            Pageable pageable
    ) {

        int page = pageable == null || pageable.isUnpaged()
                ? 0 : pageable.getPageNumber();

        int size = pageable == null || pageable.isUnpaged()
                ? 20 : pageable.getPageSize();

        return PageRequest.of(
                page,
                Math.max(1, Math.min(size, 100)),
                historySort()
        );
    }

    private Sort historySort() {

        return Sort.by(
                Sort.Order.desc("createdAt"),
                Sort.Order.desc("id")
        );
    }
}
