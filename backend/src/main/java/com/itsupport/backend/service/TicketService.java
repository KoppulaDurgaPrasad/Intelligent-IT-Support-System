
package com.itsupport.backend.service;

import com.itsupport.backend.dto.request.*;
import com.itsupport.backend.dto.response.*;

import com.itsupport.backend.entity.*;
import com.itsupport.backend.entity.enums.*;

import com.itsupport.backend.exception.*;

import com.itsupport.backend.mapper.TicketMapper;

import com.itsupport.backend.repository.TicketRepository;
import com.itsupport.backend.repository.UserRepository;

import com.itsupport.backend.mapper.SeverityMapper;
import com.itsupport.backend.util.TicketNumberGenerator;
import com.itsupport.backend.util.TicketStatusValidator;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

@Service
@RequiredArgsConstructor
@Slf4j
public class TicketService {

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final TicketMapper ticketMapper;
    private final MLPredictionService mlPredictionService;
    private final TicketHistoryService ticketHistoryService;
    private final DepartmentService departmentService;
    private final CategoryService categoryService;
    private final TicketNumberGenerator ticketNumberGenerator;
    private final TicketStatusValidator ticketStatusValidator;
    private final SeverityMapper severityMapper;
    private final PlatformTransactionManager transactionManager;

    private static final String USER_ACCESS =
            "hasRole('USER') and " +
                    "#p0 != null and " +
                    "authentication.name == #p0.toString()";

    private static final String ADMIN_ACCESS =
            "hasRole('ADMIN') and " +
                    "#p0 != null and " +
                    "authentication.name == #p0.toString()";

    @PreAuthorize(USER_ACCESS)
    public TicketResponse createTicket(
            Long userId,
            CreateTicketRequest request
    ) {

        getActiveUser(userId);

        validateTicketText(
                request.getTitle(),
                request.getDescription()
        );


        Optional<MLPredictionResponse> prediction =
                mlPredictionService.requestPrediction(
                        request.getTitle(),
                        request.getDescription()
                );

        return writeTransaction(() -> {

            User user = getActiveUser(userId);

            Ticket ticket = Ticket.builder()
                    .ticketNumber(generateUniqueTicketNumber())
                    .title(request.getTitle().trim())
                    .description(request.getDescription().trim())
                    .attachmentUrl(request.getAttachmentUrl())
                    .user(user)
                    .status(TicketStatus.PENDING)
                    .priority(Priority.MANUAL_REVIEW)
                    .ticketType(TicketType.UNKNOWN)
                    .requiresReview(true)
                    .mlProcessed(false)
                    .archived(false)
                    .build();

            mlPredictionService.applyPrediction(
                    ticket,
                    prediction
            );

            Ticket savedTicket =
                    ticketRepository.saveAndFlush(ticket);

            ticketHistoryService.recordAction(
                    savedTicket,
                    user,
                    HistoryAction.CREATED,
                    "status",
                    null,
                    TicketStatus.PENDING.name(),
                    "Ticket created successfully"
            );

            recordMLHistory(savedTicket, null);

            log.info(
                    "Ticket created. ID: {}",
                    savedTicket.getId()
            );

            return ticketMapper.toUserResponse(savedTicket);
        });
    }


    @PreAuthorize(USER_ACCESS)
    @Transactional(readOnly = true)
    public PageResponse<TicketResponse> getMyTickets(
            Long userId,
            Pageable pageable
    ) {

        getActiveUser(userId);

        Page<TicketResponse> tickets =
                ticketRepository
                        .findByUser_IdAndArchivedFalse(
                                userId,
                                normalizePageable(pageable)
                        )
                        .map(ticketMapper::toUserResponse);

        return PageResponse.from(tickets);
    }


    @PreAuthorize(USER_ACCESS)
    @Transactional(readOnly = true)
    public TicketResponse getMyTicketById(
            Long userId,
            Long ticketId
    ) {

        getActiveUser(userId);

        Ticket ticket = getOwnedTicket(
                ticketId,
                userId
        );

        return ticketMapper.toResponse(ticket);
    }


    @PreAuthorize(USER_ACCESS)
    public TicketResponse updateMyTicket(
            Long userId,
            Long ticketId,
            UpdateTicketRequest request
    ) {

        getActiveUser(userId);

        validateTicketText(
                request.getTitle(),
                request.getDescription()
        );

        Ticket existingTicket =
                getOwnedTicket(ticketId, userId);

        validateEditableTicket(existingTicket);

        Optional<MLPredictionResponse> prediction =
                mlPredictionService.requestPrediction(
                        request.getTitle(),
                        request.getDescription()
                );

        return writeTransaction(() -> {

            User user = getActiveUser(userId);

            Ticket ticket = getTicketForUpdate(ticketId);

            validateOwnership(ticket, userId);
            validateEditableTicket(ticket);

            String oldPrediction =
                    ticketHistoryService.predictionSnapshot(
                            ticket
                    );

            ticket.setTitle(request.getTitle().trim());

            ticket.setDescription(
                    request.getDescription().trim()
            );

            ticket.setAttachmentUrl(
                    request.getAttachmentUrl()
            );

            mlPredictionService.applyPrediction(
                    ticket,
                    prediction
            );

            Ticket updatedTicket =
                    ticketRepository.saveAndFlush(ticket);

            ticketHistoryService.recordAction(
                    updatedTicket,
                    user,
                    HistoryAction.UPDATED,
                    "ticketDetails",
                    null,
                    null,
                    "Ticket details updated"
            );

            recordMLHistory(
                    updatedTicket,
                    oldPrediction
            );

            return ticketMapper.toUserResponse(
                    updatedTicket
            );
        });
    }


    @PreAuthorize(USER_ACCESS)
    @Transactional
    public void deleteMyTicket(
            Long userId,
            Long ticketId
    ) {

        User user = getActiveUser(userId);

        Ticket ticket = getTicketForUpdate(ticketId);

        validateOwnership(ticket, userId);

        validateEditableTicket(ticket);

        archiveTicket(ticket, user);
    }

    @PreAuthorize(USER_ACCESS)
    @Transactional(readOnly = true)
    public PageResponse<TicketResponse> getMyTicketsByStatus(
            Long userId,
            TicketStatus status,
            Pageable pageable
    ) {

        getActiveUser(userId);

        Page<TicketResponse> tickets =
                ticketRepository
                        .findByUser_IdAndStatusAndArchivedFalse(
                                userId,
                                status,
                                normalizePageable(pageable)
                        )
                        .map(ticketMapper::toUserResponse);

        return PageResponse.from(tickets);
    }

    @PreAuthorize(USER_ACCESS)
    @Transactional(readOnly = true)
    public PageResponse<TicketResponse> searchMyTickets(
            Long userId,
            String keyword,
            Pageable pageable
    ) {

        getActiveUser(userId);

        Page<TicketResponse> tickets =
                ticketRepository.searchUserTickets(
                                userId,
                                normalizeKeyword(keyword),
                                normalizePageable(pageable)
                        )
                        .map(ticketMapper::toUserResponse);

        return PageResponse.from(tickets);
    }


    @PreAuthorize(ADMIN_ACCESS)
    @Transactional(readOnly = true)
    public PageResponse<TicketResponse> getAllTickets(
            Long adminId,
            Pageable pageable
    ) {

        requireAdmin(adminId);

        Page<TicketResponse> tickets =
                ticketRepository
                        .findByArchivedFalse(
                                normalizePageable(pageable)
                        )
                        .map(ticketMapper::toResponse);

        return PageResponse.from(tickets);
    }


    @PreAuthorize(ADMIN_ACCESS)
    @Transactional(readOnly = true)
    public TicketResponse getAdminTicketById(
            Long adminId,
            Long ticketId
    ) {

        requireAdmin(adminId);

        return ticketMapper.toResponse(
                getTicketEntity(ticketId)
        );
    }


    @PreAuthorize(ADMIN_ACCESS)
    @Transactional
    public TicketResponse reviewTicket(
            Long adminId,
            Long ticketId,
            ReviewTicketRequest request
    ) {

        User admin = requireAdmin(adminId);

        Ticket ticket = getTicketForUpdate(ticketId);

        if (ticketStatusValidator.isCompleted(
                ticket.getStatus())) {

            throw new BadRequestException(
                    "Completed tickets must be reopened before review"
            );
        }

        Category category =
                categoryService.getActiveCategoryEntity(
                        request.getCategoryId()
                );

        severityMapper.validateSeverity(
                request.getUrgencyId(),
                request.getImpactId()
        );

        TicketType calculatedType =
                severityMapper.determineTicketType(
                        request.getUrgencyId(),
                        request.getImpactId()
                );

        Priority calculatedPriority =
                severityMapper.calculatePriority(
                        request.getUrgencyId(),
                        request.getImpactId()
                );

        if (calculatedType == TicketType.UNKNOWN) {

            throw new BadRequestException(
                    "Inconsistent urgency and impact values"
            );
        }

        if (request.getTicketType() != calculatedType ||
                request.getPriority() != calculatedPriority) {

            throw new BadRequestException(
                    "Priority or ticket type does not match severity rules"
            );
        }

        String oldClassification =
                classificationSnapshot(ticket);

        Priority oldPriority = ticket.getPriority();

        Long oldCategoryId = ticket.getCategory() == null
                ? null
                : ticket.getCategory().getId();

        Long oldDepartmentId = ticket.getDepartment() == null
                ? null
                : ticket.getDepartment().getId();

        boolean overridden =
                ticket.isMlProcessed() &&
                        (
                                !Objects.equals(
                                        ticket.getPredictedCategoryId(),
                                        category.getMlCategoryId()
                                )
                                        ||
                                        !Objects.equals(
                                                ticket.getPredictedUrgencyId(),
                                                request.getUrgencyId()
                                        )
                                        ||
                                        !Objects.equals(
                                                ticket.getPredictedImpactId(),
                                                request.getImpactId()
                                        )
                                        ||
                                        ticket.getPredictedPriority()
                                                != calculatedPriority
                                        ||
                                        ticket.getPredictedTicketType()
                                                != calculatedType
                        );

        ticket.setCategory(category);

        ticket.setDepartment(
                category.getDepartment()
        );

        ticket.setUrgencyId(request.getUrgencyId());

        ticket.setUrgency(
                severityMapper.getUrgencyName(
                        request.getUrgencyId()
                )
        );

        ticket.setImpactId(request.getImpactId());

        ticket.setImpact(
                severityMapper.getImpactName(
                        request.getImpactId()
                )
        );

        ticket.setPriority(calculatedPriority);

        ticket.setPriorityId(
                severityMapper.getPriorityId(
                        calculatedPriority
                )
        );

        ticket.setTicketType(calculatedType);

        ticket.setRequiresReview(false);

        ticket.setManuallyOverridden(overridden);

        ticket.setReviewedBy(admin);

        ticket.setReviewedAt(LocalDateTime.now());

        ticket.setReviewRemarks(
                request.getReviewRemarks()
        );

        Ticket reviewedTicket =
                ticketRepository.saveAndFlush(ticket);

        ticketHistoryService.recordAction(
                reviewedTicket,
                admin,
                HistoryAction.UPDATED,
                "classification",
                oldClassification,
                classificationSnapshot(reviewedTicket),
                request.getReviewRemarks()
        );

        if (oldPriority != calculatedPriority) {

            ticketHistoryService.recordAction(
                    reviewedTicket,
                    admin,
                    HistoryAction.PRIORITY_CHANGED,
                    "priority",
                    String.valueOf(oldPriority),
                    calculatedPriority.name(),
                    "Priority reviewed by administrator"
            );
        }

        if (!Objects.equals(
                oldCategoryId,
                category.getId()
        )) {

            ticketHistoryService.recordAction(
                    reviewedTicket,
                    admin,
                    HistoryAction.CATEGORY_CHANGED,
                    "categoryId",
                    String.valueOf(oldCategoryId),
                    String.valueOf(category.getId()),
                    "Category reviewed by administrator"
            );
        }

        if (!Objects.equals(
                oldDepartmentId,
                category.getDepartment().getId()
        )) {

            ticketHistoryService.recordAction(
                    reviewedTicket,
                    admin,
                    HistoryAction.UPDATED,
                    "departmentId",
                    String.valueOf(oldDepartmentId),
                    String.valueOf(category.getDepartment().getId()),
                    "Department updated during classification"
            );
        }

        return ticketMapper.toResponse(reviewedTicket);
    }

    @PreAuthorize(ADMIN_ACCESS)
    @Transactional
    public TicketResponse assignTicket(
            Long adminId,
            Long ticketId,
            AssignTicketRequest request
    ) {

        User admin = requireAdmin(adminId);

        Ticket ticket = getTicketForUpdate(ticketId);

        if (ticket.isRequiresReview()) {

            throw new BadRequestException(
                    "Ticket classification must be reviewed first"
            );
        }

        if (!ticketStatusValidator.canAssign(
                ticket.getStatus())
                &&
                !ticketStatusValidator.canReassign(
                        ticket.getStatus())) {

            throw new BadRequestException(
                    "Ticket cannot be assigned in its current status"
            );
        }

        Department department =
                departmentService
                        .getActiveSupportDepartmentEntity(
                                request.getDepartmentId()
                        );

        User assignedAdmin =
                requireAdmin(request.getAdminId());

        String oldAssignment =
                assignmentSnapshot(ticket);

        TicketStatus oldStatus =
                ticket.getStatus();

        ticket.setDepartment(department);

        ticket.setAssignedAdmin(assignedAdmin);

        ticket.setAssignedAt(LocalDateTime.now());

        if (ticketStatusValidator.canAssign(oldStatus)) {

            ticket.setStatus(TicketStatus.ASSIGNED);
        }

        Ticket assignedTicket =
                ticketRepository.saveAndFlush(ticket);

        ticketHistoryService.recordAction(
                assignedTicket,
                admin,
                HistoryAction.ASSIGNED,
                "assignment",
                oldAssignment,
                assignmentSnapshot(assignedTicket),
                request.getRemarks()
        );

        if (oldStatus != assignedTicket.getStatus()) {

            ticketHistoryService.recordAction(
                    assignedTicket,
                    admin,
                    HistoryAction.STATUS_CHANGED,
                    "status",
                    oldStatus.name(),
                    assignedTicket.getStatus().name(),
                    "Ticket assigned"
            );
        }

        return ticketMapper.toResponse(assignedTicket);
    }

    @PreAuthorize(ADMIN_ACCESS)
    @Transactional
    public TicketResponse updateTicketStatus(
            Long adminId,
            Long ticketId,
            UpdateTicketStatusRequest request
    ) {

        User admin = requireAdmin(adminId);

        Ticket ticket = getTicketForUpdate(ticketId);

        TicketStatus oldStatus = ticket.getStatus();

        TicketStatus newStatus = request.getStatus();

        ticketStatusValidator.validateTransition(
                oldStatus,
                newStatus
        );

        if (newStatus == TicketStatus.ASSIGNED) {

            throw new BadRequestException(
                    "Use the ticket assignment operation"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        if (newStatus == TicketStatus.IN_PROGRESS) {

            if (ticket.getAssignedAdmin() == null) {

                throw new BadRequestException(
                        "Ticket must be assigned first"
                );
            }

            requireAdmin(
                    ticket.getAssignedAdmin().getId()
            );

            if (ticket.isRequiresReview()) {

                throw new BadRequestException(
                        "Ticket classification requires review"
                );
            }
        }

        if (newStatus == TicketStatus.RESOLVED) {

            if (ticket.isRequiresReview()) {

                throw new BadRequestException(
                        "Ticket classification requires review"
                );
            }

            if (request.getResolutionNotes() == null ||
                    request.getResolutionNotes().isBlank()) {

                throw new BadRequestException(
                        "Resolution notes are required"
                );
            }

            ticket.setResolutionNotes(
                    request.getResolutionNotes()
            );

            ticket.setResolvedAt(now);
        }

        if (newStatus == TicketStatus.CLOSED) {

            ticket.setClosedAt(now);
        }

        if (newStatus == TicketStatus.REOPENED) {

            if (ticket.getResolutionNotes() != null) {

                ticketHistoryService.recordAction(
                        ticket,
                        admin,
                        HistoryAction.UPDATED,
                        "previousResolutionNotes",
                        ticket.getResolutionNotes(),
                        null,
                        "Previous resolution retained in history"
                );
            }

            ticket.setResolvedAt(null);
            ticket.setClosedAt(null);
            ticket.setResolutionNotes(null);
        }

        ticket.setStatus(newStatus);

        Ticket updatedTicket =
                ticketRepository.saveAndFlush(ticket);

        HistoryAction action = switch (newStatus) {

            case RESOLVED -> HistoryAction.RESOLVED;

            case REOPENED -> HistoryAction.REOPENED;

            default -> HistoryAction.STATUS_CHANGED;
        };

        ticketHistoryService.recordAction(
                updatedTicket,
                admin,
                action,
                "status",
                oldStatus.name(),
                newStatus.name(),
                request.getRemarks()
        );

        if (newStatus == TicketStatus.RESOLVED) {

            ticketHistoryService.recordAction(
                    updatedTicket,
                    admin,
                    HistoryAction.UPDATED,
                    "resolutionNotes",
                    null,
                    updatedTicket.getResolutionNotes(),
                    "Resolution recorded"
            );
        }

        return ticketMapper.toResponse(updatedTicket);
    }

    @PreAuthorize(ADMIN_ACCESS)
    @Transactional
    public void deleteTicket(
            Long adminId,
            Long ticketId
    ) {

        User admin = requireAdmin(adminId);

        Ticket ticket = getTicketForUpdate(ticketId);

        archiveTicket(ticket, admin);
    }

    @Transactional(readOnly = true)
    public PageResponse<TicketResponse> getArchivedTickets(
            Long adminId,
            Pageable pageable
    ) {

        requireAdmin(adminId);

        return PageResponse.from(
                ticketRepository
                        .findByArchivedTrue(
                                normalizePageable(pageable)
                        )
                        .map(ticketMapper::toResponse)
        );
    }

    @PreAuthorize(ADMIN_ACCESS)
    @Transactional(readOnly = true)
    public PageResponse<TicketResponse> getTicketsByStatus(
            Long adminId,
            TicketStatus status,
            Pageable pageable
    ) {

        requireAdmin(adminId);

        return PageResponse.from(
                ticketRepository
                        .findByStatusAndArchivedFalse(
                                status,
                                normalizePageable(pageable)
                        )
                        .map(ticketMapper::toResponse)
        );
    }

    @PreAuthorize(ADMIN_ACCESS)
    @Transactional(readOnly = true)
    public PageResponse<TicketResponse> getTicketsByPriority(
            Long adminId,
            Priority priority,
            Pageable pageable
    ) {

        requireAdmin(adminId);

        return PageResponse.from(
                ticketRepository
                        .findByPriorityAndArchivedFalse(
                                priority,
                                normalizePageable(pageable)
                        )
                        .map(ticketMapper::toResponse)
        );
    }


    @PreAuthorize(ADMIN_ACCESS)
    @Transactional(readOnly = true)
    public PageResponse<TicketResponse> getTicketsByDepartment(
            Long adminId,
            Long departmentId,
            Pageable pageable
    ) {

        requireAdmin(adminId);

        return PageResponse.from(
                ticketRepository
                        .findByDepartment_IdAndArchivedFalse(
                                departmentId,
                                normalizePageable(pageable)
                        )
                        .map(ticketMapper::toResponse)
        );
    }


    @PreAuthorize(ADMIN_ACCESS)
    @Transactional(readOnly = true)
    public PageResponse<TicketResponse> getTicketsRequiringReview(
            Long adminId,
            Pageable pageable
    ) {

        requireAdmin(adminId);

        return PageResponse.from(
                ticketRepository
                        .findByRequiresReviewTrueAndArchivedFalse(
                                normalizePageable(pageable)
                        )
                        .map(ticketMapper::toResponse)
        );
    }

    @PreAuthorize(ADMIN_ACCESS)
    @Transactional(readOnly = true)
    public PageResponse<TicketResponse> searchAllTickets(
            Long adminId,
            String keyword,
            Pageable pageable
    ) {

        requireAdmin(adminId);

        return PageResponse.from(
                ticketRepository.searchTickets(
                                normalizeKeyword(keyword),
                                normalizePageable(pageable)
                        )
                        .map(ticketMapper::toResponse)
        );
    }


    private void archiveTicket(
            Ticket ticket,
            User performedBy
    ) {

        ticket.setArchived(true);

        ticket.setArchivedAt(LocalDateTime.now());

        ticketRepository.saveAndFlush(ticket);

        ticketHistoryService.recordAction(
                ticket,
                performedBy,
                HistoryAction.ARCHIVED,
                "archived",
                "false",
                "true",
                "Ticket archived successfully"
        );
    }

    private void recordMLHistory(
            Ticket ticket,
            String oldPrediction
    ) {

        ticketHistoryService.recordSystemAction(
                ticket,
                HistoryAction.UPDATED,
                "mlPrediction",
                oldPrediction,

                ticketHistoryService.predictionSnapshot(
                        ticket
                ),

                ticket.isMlProcessed()
                        ? "Automatic ML classification completed"
                        : "ML classification unavailable. Manual review required"
        );
    }

    private String classificationSnapshot(Ticket ticket) {

        return String.format(
                "Category: %s, Department: %s, "
                        + "Urgency: %s, Impact: %s, "
                        + "Priority: %s, Type: %s",

                ticket.getCategory() == null
                        ? null
                        : ticket.getCategory().getName(),

                ticket.getDepartment() == null
                        ? null
                        : ticket.getDepartment().getName(),

                ticket.getUrgency(),
                ticket.getImpact(),
                ticket.getPriority(),
                ticket.getTicketType()
        );
    }

    private String assignmentSnapshot(Ticket ticket) {

        return String.format(
                "Department ID: %s, Admin ID: %s",

                ticket.getDepartment() == null
                        ? null
                        : ticket.getDepartment().getId(),

                ticket.getAssignedAdmin() == null
                        ? null
                        : ticket.getAssignedAdmin().getId()
        );
    }


    private Ticket getTicketEntity(Long ticketId) {

        return ticketRepository.findById(ticketId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Ticket", "id", ticketId
                        )
                );
    }

    private Ticket getTicketForUpdate(Long ticketId) {

        Ticket ticket = ticketRepository
                .findByIdForUpdate(ticketId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Ticket", "id", ticketId
                        )
                );

        if (ticket.isArchived()) {

            throw new BadRequestException(
                    "Archived tickets cannot be modified"
            );
        }

        return ticket;
    }

    private Ticket getOwnedTicket(
            Long ticketId,
            Long userId
    ) {

        return ticketRepository
                .findByIdAndUser_IdAndArchivedFalse(
                        ticketId,
                        userId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Ticket", "id", ticketId
                        )
                );
    }

    private void validateOwnership(
            Ticket ticket,
            Long userId
    ) {

        if (!ticket.getUser().getId().equals(userId)) {

            throw new ForbiddenException(
                    "You cannot access this ticket"
            );
        }
    }

    private void validateEditableTicket(Ticket ticket) {

        if (ticket.isArchived()
                || ticket.getAssignedAdmin() != null
                || !ticketStatusValidator.canUserEdit(
                ticket.getStatus())) {

            throw new BadRequestException(
                    "Only unassigned pending tickets can be modified"
            );
        }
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


    private User requireAdmin(Long adminId) {

        User admin = getActiveUser(adminId);

        if (admin.getRole() != Role.ADMIN) {

            throw new ForbiddenException(
                    "Administrator access is required"
            );
        }

        return admin;
    }

    private String generateUniqueTicketNumber() {

        for (int attempt = 0; attempt < 5; attempt++) {

            String ticketNumber =
                    ticketNumberGenerator.generate();

            if (!ticketRepository
                    .existsByTicketNumber(ticketNumber)) {

                return ticketNumber;
            }
        }

        throw new IllegalStateException(
                "Unable to generate ticket number"
        );
    }

    private void validateTicketText(
            String title,
            String description
    ) {

        if (title == null ||
                title.trim().length() < 5 ||
                title.trim().length() > 300) {

            throw new BadRequestException(
                    "Title must contain 5 to 300 characters"
            );
        }

        if (description == null ||
                description.trim().length() < 10 ||
                description.trim().length() > 10000) {

            throw new BadRequestException(
                    "Description must contain 10 to 10000 characters"
            );
        }
    }

    private Pageable normalizePageable(Pageable pageable) {

        int page = pageable == null || pageable.isUnpaged()
                ? 0 : pageable.getPageNumber();

        int size = pageable == null || pageable.isUnpaged()
                ? 20 : pageable.getPageSize();

        return PageRequest.of(
                page,
                Math.max(1, Math.min(size, 100)),
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("id")
                )
        );
    }

    private String normalizeKeyword(String keyword) {

        return keyword == null ? "" : keyword.trim();
    }

    private <T> T writeTransaction(Supplier<T> action) {

        TransactionTemplate template =
                new TransactionTemplate(transactionManager);

        return template.execute(
                status -> action.get()
        );
    }
}
