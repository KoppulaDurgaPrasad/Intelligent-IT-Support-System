package com.itsupport.backend.dto.response;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponse {

    private Long id;

    private Integer mlCategoryId;

    private String name;

    private String description;

    private DepartmentResponse department;

    private boolean active;
}
