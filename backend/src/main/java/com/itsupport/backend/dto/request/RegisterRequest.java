package com.itsupport.backend.dto.request;

import com.itsupport.backend.entity.enums.Gender;

import jakarta.validation.constraints.*;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {

    @NotBlank(message = "Employee ID is required")
    @Size(max = 30)
    private String employeeId;

    @NotBlank(message = "First name is required")
    @Size(max = 50)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 50)
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email address")
    @Size(max = 150)
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 12, max = 72,
            message = "Password must contain 12 to 72 characters")
    private String password;

    @NotNull(message = "Date of birth is required")
    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    @NotNull(message = "Gender is required")
    private Gender gender;

    @NotBlank(message = "Contact number is required")
    @Pattern(
            regexp = "^\\+?[0-9]{10,15}$",
            message = "Invalid contact number"
    )
    private String contactNumber;

    @Pattern(
            regexp = "^$|^\\+?[0-9]{10,15}$",
            message = "Invalid alternate contact number"
    )
    private String alternateContactNumber;

    @Size(max = 500)
    private String address;

    @Size(max = 100)
    private String city;

    @Size(max = 100)
    private String state;

    @Size(max = 100)
    private String country;

    @Size(max = 15)
    private String postalCode;

    @NotNull(message = "Department is required")
    @Positive
    private Long departmentId;

    @Size(max = 100)
    private String designation;

    @Size(max = 100)
    private String officeLocation;

    @PastOrPresent
    private LocalDate joiningDate;

    @NotBlank(message = "Confirm password is required")
    @Size(min = 12, max = 72)
    @lombok.ToString.Exclude
    private String confirmPassword;
}
