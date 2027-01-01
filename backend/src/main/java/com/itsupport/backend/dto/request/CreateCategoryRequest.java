
package com.itsupport.backend.dto.request;

import jakarta.validation.constraints.*;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCategoryRequest {

    @NotNull(message = "Category mapping ID is required")
    @Min(value = 1000,
            message = "Manual category IDs must start from 1000")
    private Integer mlCategoryId;

    @NotBlank(message = "Category name is required")
    @Size(max = 150)
    private String name;

    @Size(max = 500)
    private String description;

    @NotNull(message = "Department ID is required")
    @Positive(message = "Invalid department ID")
    private Long departmentId;
}
