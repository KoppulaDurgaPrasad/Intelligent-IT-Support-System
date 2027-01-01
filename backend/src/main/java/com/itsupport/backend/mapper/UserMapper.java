
package com.itsupport.backend.mapper;

import com.itsupport.backend.entity.User;
import com.itsupport.backend.dto.response.UserResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserMapper {

    private final DepartmentMapper departmentMapper;

    public UserResponse toResponse(User user) {

        if (user == null) {
            return null;
        }

        return UserResponse.builder()
                .id(user.getId())
                .employeeId(user.getEmployeeId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .dateOfBirth(user.getDateOfBirth())
                .age(user.getAge())
                .gender(user.getGender())
                .contactNumber(user.getContactNumber())
                .alternateContactNumber(
                        user.getAlternateContactNumber()
                )
                .address(user.getAddress())
                .city(user.getCity())
                .state(user.getState())
                .country(user.getCountry())
                .postalCode(user.getPostalCode())
                .department(
                        departmentMapper.toResponse(
                                user.getDepartment()
                        )
                )
                .designation(user.getDesignation())
                .officeLocation(user.getOfficeLocation())
                .joiningDate(user.getJoiningDate())
                .profileImageUrl(user.getProfileImageUrl())
                .role(user.getRole())
                .active(user.isActive())
                .lastLogin(user.getLastLogin())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())

                .build();
    }
}
