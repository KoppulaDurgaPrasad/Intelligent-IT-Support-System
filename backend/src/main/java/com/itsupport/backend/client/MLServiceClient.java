
package com.itsupport.backend.client;

import com.itsupport.backend.dto.request.MLPredictionRequest;
import com.itsupport.backend.dto.response.MLPredictionResponse;
import com.itsupport.backend.exception.MLServiceException;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.Map;
import java.util.Set;

@Component
@Slf4j
public class MLServiceClient {

    private final RestClient restClient;

    private static final Set<Integer> VALID_CATEGORIES =
            Set.of(1, 3, 4, 5, 6, 7, 8, 9, 11, 12);

    public MLServiceClient(
            @Qualifier("mlRestClient") RestClient restClient
    ) {

        this.restClient = restClient;
    }


    public MLPredictionResponse predictTicket(
            String title,
            String description
    ) {

        if (title == null || title.isBlank()) {

            throw new IllegalArgumentException(
                    "Ticket title is required"
            );
        }

        MLPredictionRequest request =
                MLPredictionRequest.builder()
                        .title(title)
                        .description(
                                description == null
                                        ? ""
                                        : description
                        )
                        .build();

        try {

            log.info("Sending ticket to ML service.");

            MLPredictionResponse response = restClient
                    .post()
                    .uri("/predict")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(MLPredictionResponse.class);

            validatePrediction(response);

            log.info(
                    "ML prediction completed. Category ID: {}, "
                            + "Urgency ID: {}, Impact ID: {}, Priority: {}",
                    response.getCategoryId(),
                    response.getUrgencyId(),
                    response.getImpactId(),
                    response.getPriority()
            );

            return response;

        } catch (ResourceAccessException exception) {

            log.warn("ML service is unavailable or timed out.");

            throw new MLServiceException(
                    "Unable to connect to ML service.",
                    exception
            );

        } catch (RestClientResponseException exception) {

            log.warn(
                    "ML service returned HTTP status: {}",
                    exception.getStatusCode()
            );

            throw new MLServiceException(
                    "ML service returned an error.",
                    exception
            );

        } catch (RestClientException exception) {

            log.warn("ML service communication failed.");

            throw new MLServiceException(
                    "Failed to process ML prediction.",
                    exception
            );
        }
    }


    private void validatePrediction(
            MLPredictionResponse response
    ) {

        if (response == null) {

            throw new MLServiceException(
                    "Empty prediction response received."
            );
        }

        if (response.getCategoryId() == null ||
                !VALID_CATEGORIES.contains(
                        response.getCategoryId()
                )) {

            throw new MLServiceException(
                    "Invalid ML category ID."
            );
        }

        if (response.getCategoryName() == null ||
                response.getCategoryName().isBlank()) {

            throw new MLServiceException(
                    "Missing category name."
            );
        }

        if (response.getDepartment() == null ||
                response.getDepartment().isBlank()) {

            throw new MLServiceException(
                    "Missing predicted department."
            );
        }

        if (response.getUrgencyId() == null ||
                response.getUrgencyId() < 0 ||
                response.getUrgencyId() > 3) {

            throw new MLServiceException(
                    "Invalid urgency prediction."
            );
        }

        if (response.getImpactId() == null ||
                response.getImpactId() < 0 ||
                response.getImpactId() > 4) {

            throw new MLServiceException(
                    "Invalid impact prediction."
            );
        }

        if (response.getPriorityId() != null &&
                (response.getPriorityId() < 1 ||
                        response.getPriorityId() > 4)) {

            throw new MLServiceException(
                    "Invalid priority ID."
            );
        }

        if (response.getPriority() == null ||
                response.getPriority().isBlank()) {

            throw new MLServiceException(
                    "Missing priority prediction."
            );
        }

        if (response.getTicketType() == null ||
                response.getTicketType().isBlank()) {

            throw new MLServiceException(
                    "Missing ticket type."
            );
        }

        if (response.getUrgency() == null ||
                response.getUrgency().isBlank() ||
                response.getImpact() == null ||
                response.getImpact().isBlank()) {

            throw new MLServiceException(
                    "Missing severity labels."
            );
        }

        if (response.getRequiresReview() == null) {

            throw new MLServiceException(
                    "Missing ML review information."
            );
        }
    }


    public boolean isServiceHealthy() {

        try {

            Map<String, Object> response = restClient
                    .get()
                    .uri("/health")
                    .retrieve()
                    .body(
                            new ParameterizedTypeReference<
                                    Map<String, Object>>() {}
                    );

            return response != null
                    && "healthy".equalsIgnoreCase(
                    String.valueOf(response.get("status"))
            )
                    && response.get("models_loaded") instanceof Number count
                    && count.intValue() == 3;

        } catch (RestClientException exception) {

            log.warn("ML service health check failed.");

            return false;
        }
    }
}
