
package com.itsupport.backend.mapper;

import com.itsupport.backend.entity.Category;
import com.itsupport.backend.dto.response.CategoryResponse;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CategoryMapper {

    private final DepartmentMapper departmentMapper;

    public CategoryResponse toResponse(Category category) {

        if (category == null) {
            return null;
        }

        return CategoryResponse.builder()
                .id(category.getId())
                .mlCategoryId(category.getMlCategoryId())
                .name(category.getName())
                .description(category.getDescription())
                .department(
                        departmentMapper.toResponse(
                                category.getDepartment()
                        )
                )
                .active(category.isActive())
                .build();
    }
}
