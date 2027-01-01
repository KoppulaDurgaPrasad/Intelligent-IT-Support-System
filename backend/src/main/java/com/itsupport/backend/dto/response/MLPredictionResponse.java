package com.itsupport.backend.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MLPredictionResponse {

    private String title;

    private String description;

    @JsonProperty("ticket_type")
    private String ticketType;

    @JsonProperty("category_id")
    private Integer categoryId;

    @JsonProperty("category_name")
    private String categoryName;

    private String department;

    @JsonProperty("urgency_id")
    private Integer urgencyId;

    private String urgency;

    @JsonProperty("impact_id")
    private Integer impactId;

    private String impact;

    @JsonProperty("priority_id")
    private Integer priorityId;

    private String priority;

    @JsonProperty("requires_review")
    private Boolean requiresReview;
}
