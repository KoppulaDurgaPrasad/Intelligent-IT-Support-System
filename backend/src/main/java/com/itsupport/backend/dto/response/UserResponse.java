package com.itsupport.backend.dto.response;

import com.itsupport.backend.entity.enums.Gender;
import com.itsupport.backend.entity.enums.Role;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {

    private Long id;

    private String employeeId;

    private String firstName;

    private String lastName;

    private String fullName;

    private String email;

    private LocalDate dateOfBirth;

    private Integer age;

    private Gender gender;

    private String contactNumber;

    private String alternateContactNumber;

    private String address;

    private String city;

    private String state;

    private String country;

    private String postalCode;

    private DepartmentResponse department;

    private String designation;

    private String officeLocation;

    private LocalDate joiningDate;

    private String profileImageUrl;

    private Role role;

    private boolean active;

    private LocalDateTime lastLogin;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
