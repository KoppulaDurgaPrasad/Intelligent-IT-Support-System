
package com.itsupport.backend.service;

import com.itsupport.backend.client.MLServiceClient;
import com.itsupport.backend.dto.response.MLPredictionResponse;

import com.itsupport.backend.entity.Category;
import com.itsupport.backend.entity.Ticket;

import com.itsupport.backend.entity.enums.Priority;
import com.itsupport.backend.entity.enums.TicketType;
import com.itsupport.backend.entity.enums.TicketStatus;

import com.itsupport.backend.exception.BadRequestException;
import com.itsupport.backend.exception.MLServiceException;

import com.itsupport.backend.mapper.SeverityMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class MLPredictionService {

    private final MLServiceClient mlServiceClient;

    private final CategoryService categoryService;

    private final SeverityMapper severityMapper;


    public Optional<MLPredictionResponse> requestPrediction(
            String title,
            String description
    ) {

        try {

            MLPredictionResponse prediction =
                    mlServiceClient.predictTicket(
                            title,
                            description
                    );

            validatePrediction(prediction);

            return Optional.of(prediction);

        } catch (MLServiceException | BadRequestException exception) {

            log.warn(
                    "ML prediction failed. Manual review required."
            );

            return Optional.empty();
        }
    }


    private void validatePrediction(
            MLPredictionResponse prediction
    ) {

        Integer urgencyId = prediction.getUrgencyId();

        Integer impactId = prediction.getImpactId();

        severityMapper.validateSeverity(
                urgencyId,
                impactId
        );

        Priority expectedPriority =
                severityMapper.calculatePriority(
                        urgencyId,
                        impactId
                );

        Priority receivedPriority =
                severityMapper.parsePriority(
                        prediction.getPriority()
                );

        TicketType expectedTicketType =
                severityMapper.determineTicketType(
                        urgencyId,
                        impactId
                );

        TicketType receivedTicketType =
                severityMapper.parseTicketType(
                        prediction.getTicketType()
                );

        Integer expectedPriorityId =
                severityMapper.getPriorityId(
                        expectedPriority
                );

        if (expectedPriority != receivedPriority
                || expectedTicketType != receivedTicketType
                || !Objects.equals(
                expectedPriorityId,
                prediction.getPriorityId()
        )
                || !severityMapper.getUrgencyName(urgencyId)
                .equalsIgnoreCase(prediction.getUrgency())
                || !severityMapper.getImpactName(impactId)
                .equalsIgnoreCase(prediction.getImpact())) {

            throw new MLServiceException(
                    "Inconsistent ML prediction received"
            );
        }
    }


    @Transactional(propagation = Propagation.MANDATORY)
    public void applyPrediction(
            Ticket ticket,
            Optional<MLPredictionResponse> prediction
    ) {

        if (ticket.isArchived()
                || ticket.getStatus() != TicketStatus.PENDING
                || ticket.getAssignedAdmin() != null) {

            throw new BadRequestException(
                    "ML predictions can only be applied "
                            + "to unassigned pending tickets"
            );
        }

        resetPrediction(ticket);

        if (prediction.isEmpty()) {

            applyFallback(ticket);

            return;
        }

        MLPredictionResponse response = prediction.get();

        Priority priority =
                severityMapper.parsePriority(
                        response.getPriority()
                );

        TicketType ticketType =
                severityMapper.parseTicketType(
                        response.getTicketType()
                );

        ticket.setPredictedCategoryId(
                response.getCategoryId()
        );

        ticket.setPredictedCategoryName(
                response.getCategoryName()
        );

        ticket.setPredictedDepartment(
                response.getDepartment()
        );

        ticket.setPredictedUrgencyId(
                response.getUrgencyId()
        );

        ticket.setPredictedUrgency(
                response.getUrgency()
        );

        ticket.setPredictedImpactId(
                response.getImpactId()
        );

        ticket.setPredictedImpact(
                response.getImpact()
        );

        ticket.setPredictedPriorityId(
                response.getPriorityId()
        );

        ticket.setPredictedPriority(priority);

        ticket.setPredictedTicketType(ticketType);

        ticket.setPredictedAt(
                LocalDateTime.now()
        );

        ticket.setUrgencyId(
                response.getUrgencyId()
        );

        ticket.setUrgency(
                response.getUrgency()
        );

        ticket.setImpactId(
                response.getImpactId()
        );

        ticket.setImpact(
                response.getImpact()
        );

        ticket.setPriority(priority);

        ticket.setPriorityId(
                severityMapper.getPriorityId(priority)
        );

        ticket.setTicketType(ticketType);

        Optional<Category> category =
                categoryService.findActiveCategoryByMlId(
                        response.getCategoryId()
                );

        if (category.isPresent()) {

            Category selectedCategory = category.get();

            ticket.setCategory(selectedCategory);

            ticket.setDepartment(
                    selectedCategory.getDepartment()
            );

        } else {

            ticket.setCategory(null);

            ticket.setDepartment(null);

            ticket.setPriority(Priority.MANUAL_REVIEW);

            ticket.setPriorityId(null);

            log.warn(
                    "Predicted category is unavailable. ML ID: {}",
                    response.getCategoryId()
            );
        }

        ticket.setMlProcessed(true);

        ticket.setRequiresReview(true);

        ticket.setManuallyOverridden(false);

        log.info(
                "ML prediction applied. Category ID: {}",
                response.getCategoryId()
        );
    }

    private void applyFallback(Ticket ticket) {

        ticket.setCategory(null);
        ticket.setDepartment(null);

        ticket.setPriority(Priority.MANUAL_REVIEW);
        ticket.setPriorityId(null);

        ticket.setTicketType(TicketType.UNKNOWN);

        ticket.setMlProcessed(false);

        ticket.setRequiresReview(true);

        ticket.setManuallyOverridden(false);

        log.info("Ticket requires manual classification.");
    }

    private void resetPrediction(Ticket ticket) {

        ticket.setPredictedCategoryId(null);
        ticket.setPredictedCategoryName(null);
        ticket.setPredictedDepartment(null);
        ticket.setPredictedUrgencyId(null);
        ticket.setPredictedUrgency(null);
        ticket.setPredictedImpactId(null);
        ticket.setPredictedImpact(null);
        ticket.setPredictedPriorityId(null);
        ticket.setPredictedPriority(null);
        ticket.setPredictedTicketType(null);
        ticket.setPredictedAt(null);
        ticket.setCategory(null);
        ticket.setDepartment(null);
        ticket.setUrgencyId(null);
        ticket.setUrgency(null);
        ticket.setImpactId(null);
        ticket.setImpact(null);
        ticket.setPriorityId(null);
        ticket.setPriority(Priority.MANUAL_REVIEW);
        ticket.setTicketType(TicketType.UNKNOWN);
        ticket.setMlProcessed(false);
        ticket.setRequiresReview(true);
        ticket.setManuallyOverridden(false);
        ticket.setReviewedBy(null);
        ticket.setReviewedAt(null);
        ticket.setReviewRemarks(null);
    }
}
