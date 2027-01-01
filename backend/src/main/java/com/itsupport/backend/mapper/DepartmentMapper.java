
package com.itsupport.backend.mapper;

import com.itsupport.backend.entity.Department;
import com.itsupport.backend.dto.response.DepartmentResponse;

import org.springframework.stereotype.Component;

@Component
public class DepartmentMapper {

    public DepartmentResponse toResponse(Department department) {

        if (department == null) {
            return null;
        }

        return DepartmentResponse.builder()
                .id(department.getId())
                .name(department.getName())
                .departmentCode(department.getDepartmentCode())
                .description(department.getDescription())
                .email(department.getEmail())
                .contactNumber(department.getContactNumber())
                .location(department.getLocation())
                .supportDepartment(department.isSupportDepartment())
                .active(department.isActive())
                .build();
    }
}
