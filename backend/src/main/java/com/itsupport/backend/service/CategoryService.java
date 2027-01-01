
package com.itsupport.backend.service;

import com.itsupport.backend.dto.request.CreateCategoryRequest;
import com.itsupport.backend.dto.request.UpdateCategoryRequest;
import com.itsupport.backend.dto.response.CategoryResponse;

import com.itsupport.backend.entity.Category;
import com.itsupport.backend.entity.Department;

import com.itsupport.backend.exception.BadRequestException;
import com.itsupport.backend.exception.DuplicateResourceException;
import com.itsupport.backend.exception.ResourceNotFoundException;

import com.itsupport.backend.mapper.CategoryMapper;
import com.itsupport.backend.repository.CategoryRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;
    private final DepartmentService departmentService;

    public List<CategoryResponse> getAllCategories() {

        return categoryRepository.findAll()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    public List<CategoryResponse> getActiveCategories() {

        return categoryRepository.findByActiveTrue()
                .stream()
                .filter(category ->
                        category.getDepartment().isActive()
                )
                .map(categoryMapper::toResponse)
                .toList();
    }

    public CategoryResponse getCategoryById(Long id) {

        return categoryMapper.toResponse(
                getCategoryEntity(id)
        );
    }

    public CategoryResponse getCategoryByMlId(
            Integer mlCategoryId
    ) {

        Category category = categoryRepository
                .findByMlCategoryId(mlCategoryId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Category",
                                "ML category ID",
                                mlCategoryId
                        )
                );

        return categoryMapper.toResponse(category);
    }


    public List<CategoryResponse> getCategoriesByDepartment(
            Long departmentId
    ) {

        departmentService.getDepartmentEntity(
                departmentId
        );

        return categoryRepository
                .findByDepartment_Id(departmentId)
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    public List<CategoryResponse>
    getActiveCategoriesByDepartment(Long departmentId) {

        departmentService.getActiveSupportDepartmentEntity(
                departmentId
        );

        return categoryRepository
                .findByDepartment_IdAndActiveTrue(departmentId)
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    public Category getCategoryEntity(Long id) {

        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Category", "id", id
                        )
                );
    }

    public Category getActiveCategoryEntity(Long id) {

        Category category = getCategoryEntity(id);

        if (!category.isActive()) {

            throw new BadRequestException(
                    "Category is inactive"
            );
        }

        Department department = category.getDepartment();

        if (!department.isActive() ||
                !department.isSupportDepartment()) {

            throw new BadRequestException(
                    "Category support department is unavailable"
            );
        }

        return category;
    }

    public Optional<Category> findActiveCategoryByMlId(
            Integer mlCategoryId
    ) {

        if (mlCategoryId == null) {

            return Optional.empty();
        }

        return categoryRepository
                .findByMlCategoryIdAndActiveTrue(mlCategoryId)
                .filter(category ->
                        category.getDepartment().isActive()
                                &&
                                category.getDepartment()
                                        .isSupportDepartment()
                );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public CategoryResponse createCategory(
            CreateCategoryRequest request
    ) {

        String name = request.getName().trim();

        Integer mlCategoryId = request.getMlCategoryId();

        if (mlCategoryId == null || mlCategoryId < 1000) {

            throw new BadRequestException(
                    "Manual category IDs must start from 1000"
            );
        }

        if (categoryRepository
                .existsByMlCategoryId(mlCategoryId)) {

            throw new DuplicateResourceException(
                    "Category mapping ID already exists"
            );
        }

        if (categoryRepository
                .existsByNameIgnoreCase(name)) {

            throw new DuplicateResourceException(
                    "Category name already exists"
            );
        }

        Department department = departmentService
                .getActiveSupportDepartmentEntity(
                        request.getDepartmentId()
                );

        Category category = Category.builder()
                .mlCategoryId(mlCategoryId)
                .name(name)
                .description(request.getDescription())
                .department(department)
                .active(true)
                .build();

        Category savedCategory =
                categoryRepository.save(category);

        log.info(
                "Category created. ID: {}",
                savedCategory.getId()
        );

        return categoryMapper.toResponse(savedCategory);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public CategoryResponse updateCategory(
            Long id,
            UpdateCategoryRequest request
    ) {

        Category category = getCategoryEntity(id);

        String name = request.getName().trim();

        categoryRepository.findByNameIgnoreCase(name)
                .filter(existing ->
                        !existing.getId().equals(id)
                )
                .ifPresent(existing -> {

                    throw new DuplicateResourceException(
                            "Category name already exists"
                    );
                });

        Department department = departmentService
                .getActiveSupportDepartmentEntity(
                        request.getDepartmentId()
                );

        category.setName(name);
        category.setDescription(request.getDescription());
        category.setDepartment(department);

        Category updatedCategory =
                categoryRepository.save(category);

        log.info("Category updated. ID: {}", id);

        return categoryMapper.toResponse(updatedCategory);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public CategoryResponse activateCategory(Long id) {

        Category category = getCategoryEntity(id);

        departmentService.getActiveSupportDepartmentEntity(
                category.getDepartment().getId()
        );

        category.setActive(true);

        log.info("Category activated. ID: {}", id);

        return categoryMapper.toResponse(
                categoryRepository.save(category)
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public CategoryResponse deactivateCategory(Long id) {

        Category category = getCategoryEntity(id);

        category.setActive(false);

        log.info("Category deactivated. ID: {}", id);

        return categoryMapper.toResponse(
                categoryRepository.save(category)
        );
    }
}
