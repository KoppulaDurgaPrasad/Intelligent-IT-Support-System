
package com.itsupport.backend.mapper;

import com.itsupport.backend.entity.enums.Priority;
import com.itsupport.backend.entity.enums.TicketType;
import com.itsupport.backend.exception.BadRequestException;

import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Map;

@Component
public class SeverityMapper {

    private static final Map<Integer, String> URGENCY_MAP =
            Map.of(
                    0, "High",
                    1, "Medium",
                    2, "Low",
                    3, "Not Applicable"
            );

    private static final Map<Integer, String> IMPACT_MAP =
            Map.of(
                    0, "Security Sensitive",
                    1, "High",
                    2, "Medium",
                    3, "Low",
                    4, "Not Applicable"
            );

    private static final Map<Integer, Priority> PRIORITY_MAP =
            Map.of(
                    1, Priority.CRITICAL,
                    2, Priority.HIGH,
                    3, Priority.MEDIUM,
                    4, Priority.LOW
            );

    private static final Map<String, Integer> PRIORITY_MATRIX =
            Map.of(
                    "0-1", 1,
                    "0-2", 2,
                    "0-3", 3,

                    "1-1", 2,
                    "1-2", 3,
                    "1-3", 4,

                    "2-1", 3,
                    "2-2", 4,
                    "2-3", 4
            );


    public String getUrgencyName(Integer urgencyId) {

        if (urgencyId == null ||
                !URGENCY_MAP.containsKey(urgencyId)) {

            throw new BadRequestException(
                    "Invalid urgency ID"
            );
        }

        return URGENCY_MAP.get(urgencyId);
    }


    public String getImpactName(Integer impactId) {

        if (impactId == null ||
                !IMPACT_MAP.containsKey(impactId)) {

            throw new BadRequestException(
                    "Invalid impact ID"
            );
        }

        return IMPACT_MAP.get(impactId);
    }

    public Priority getPriority(Integer priorityId) {

        if (priorityId == null ||
                !PRIORITY_MAP.containsKey(priorityId)) {

            throw new BadRequestException(
                    "Invalid priority ID"
            );
        }

        return PRIORITY_MAP.get(priorityId);
    }


    public Integer getPriorityId(Priority priority) {

        if (priority == null) {
            return null;
        }

        return switch (priority) {

            case CRITICAL -> 1;
            case HIGH -> 2;
            case MEDIUM -> 3;
            case LOW -> 4;

            case NOT_APPLICABLE,
                 MANUAL_REVIEW,
                 SECURITY_REVIEW -> null;
        };
    }


    public Priority parsePriority(String value) {

        if (value == null || value.isBlank()) {

            throw new BadRequestException(
                    "Priority value is required"
            );
        }

        try {

            return Priority.valueOf(
                    normalize(value)
            );

        } catch (IllegalArgumentException exception) {

            throw new BadRequestException(
                    "Unsupported priority value"
            );
        }
    }


    public TicketType parseTicketType(String value) {

        if (value == null || value.isBlank()) {

            throw new BadRequestException(
                    "Ticket type is required"
            );
        }

        try {

            return TicketType.valueOf(
                    normalize(value)
            );

        } catch (IllegalArgumentException exception) {

            throw new BadRequestException(
                    "Unsupported ticket type"
            );
        }
    }

    public TicketType determineTicketType(
            Integer urgencyId,
            Integer impactId
    ) {

        validateSeverity(urgencyId, impactId);

        if (urgencyId == 3 && impactId == 4) {

            return TicketType.SERVICE_REQUEST;
        }

        if (urgencyId == 3 || impactId == 4) {

            return TicketType.UNKNOWN;
        }

        return TicketType.INCIDENT;
    }


    public Priority calculatePriority(
            Integer urgencyId,
            Integer impactId
    ) {

        validateSeverity(urgencyId, impactId);

        if (urgencyId == 3 && impactId == 4) {

            return Priority.NOT_APPLICABLE;
        }

        if (urgencyId == 3 || impactId == 4) {

            return Priority.MANUAL_REVIEW;
        }

        if (impactId == 0) {

            return Priority.SECURITY_REVIEW;
        }

        String key = urgencyId + "-" + impactId;

        Integer priorityId = PRIORITY_MATRIX.get(key);

        if (priorityId == null) {

            return Priority.MANUAL_REVIEW;
        }

        return getPriority(priorityId);
    }


    public Integer calculatePriorityId(
            Integer urgencyId,
            Integer impactId
    ) {

        Priority priority = calculatePriority(
                urgencyId,
                impactId
        );

        return getPriorityId(priority);
    }


    public void validateSeverity(
            Integer urgencyId,
            Integer impactId
    ) {

        getUrgencyName(urgencyId);
        getImpactName(impactId);
    }


    private String normalize(String value) {

        return value.trim()
                .toUpperCase(Locale.ROOT)
                .replaceAll("[\\s-]+", "_");
    }
}
