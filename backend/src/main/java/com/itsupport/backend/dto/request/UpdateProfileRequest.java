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
public class UpdateProfileRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 50)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 50)
    private String lastName;

    @Past(message = "Date of birth must be in the past")
    private LocalDate dateOfBirth;

    private Gender gender;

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

    @Size(max = 500)
    private String profileImageUrl;
}
