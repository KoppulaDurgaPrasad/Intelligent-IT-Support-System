package com.itsupport.backend.dto.response;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentResponse {

    private Long id;

    private String name;

    private String departmentCode;

    private String description;

    private String email;

    private String contactNumber;

    private String location;

    private boolean supportDepartment;

    private boolean active;
}
