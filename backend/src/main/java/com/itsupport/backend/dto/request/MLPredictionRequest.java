package com.itsupport.backend.dto.request;

import jakarta.validation.constraints.*;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MLPredictionRequest {

    @NotBlank
    @Size(max = 300)
    private String title;

    @NotNull
    @Size(max = 10000)
    private String description;
}
