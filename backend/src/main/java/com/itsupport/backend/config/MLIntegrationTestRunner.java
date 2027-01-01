
package com.itsupport.backend.config;

import com.itsupport.backend.client.MLServiceClient;
import com.itsupport.backend.dto.response.MLPredictionResponse;
import com.itsupport.backend.exception.MLServiceException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("ml-test")
@RequiredArgsConstructor
@Slf4j
public class MLIntegrationTestRunner
        implements CommandLineRunner {

    private final MLServiceClient mlServiceClient;

    @Override
    public void run(String... args) {

        log.info("Starting ML integration test.");

        boolean healthy =
                mlServiceClient.isServiceHealthy();

        log.info("ML service healthy: {}", healthy);

        if (!healthy) {

            log.warn("ML service is not running.");

            return;
        }

        try {

            MLPredictionResponse prediction =
                    mlServiceClient.predictTicket(
                            "Company network is down",
                            "All employees are unable to access company servers"
                    );

            log.info("================================");

            log.info("ML PREDICTION RESULT");

            log.info("Ticket type: {}",
                    prediction.getTicketType());

            log.info("Category ID: {}",
                    prediction.getCategoryId());

            log.info("Category: {}",
                    prediction.getCategoryName());

            log.info("Department: {}",
                    prediction.getDepartment());

            log.info("Urgency: {}",
                    prediction.getUrgency());

            log.info("Impact: {}",
                    prediction.getImpact());

            log.info("Priority: {}",
                    prediction.getPriority());

            log.info("Requires review: {}",
                    prediction.getRequiresReview());

            log.info("ML integration test successful.");

            log.info("================================");

        } catch (MLServiceException exception) {

            log.error(
                    "ML integration test failed: {}",
                    exception.getMessage()
            );
        }
    }
}
