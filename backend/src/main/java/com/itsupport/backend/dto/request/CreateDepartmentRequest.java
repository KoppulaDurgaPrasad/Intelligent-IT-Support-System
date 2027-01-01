
package com.itsupport.backend.dto.request;

import jakarta.validation.constraints.*;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateDepartmentRequest {

    @NotBlank(message = "Department name is required")
    @Size(max = 100)
    private String name;

    @NotBlank(message = "Department code is required")
    @Size(max = 30)
    @Pattern(
            regexp = "^[A-Za-z0-9_-]+$",
            message = "Invalid department code"
    )
    private String departmentCode;

    @Size(max = 500)
    private String description;

    @Email(message = "Invalid email address")
    @Size(max = 150)
    private String email;

    @Pattern(
            regexp = "^$|^\\+?[0-9]{10,15}$",
            message = "Invalid contact number"
    )
    private String contactNumber;

    @Size(max = 150)
    private String location;

    @NotNull(message = "Department type is required")
    private Boolean supportDepartment;
}
