package com.itsupport.backend.controller;

import com.itsupport.backend.dto.request.CreateCategoryRequest;
import com.itsupport.backend.dto.request.UpdateCategoryRequest;

import com.itsupport.backend.dto.response.CategoryResponse;

import com.itsupport.backend.service.CategoryService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;


    @GetMapping
    public ResponseEntity<List<CategoryResponse>>
    getAllCategories() {

        return success(
                categoryService.getAllCategories()
        );
    }


    @GetMapping("/active")
    public ResponseEntity<List<CategoryResponse>>
    getActiveCategories() {

        return success(
                categoryService.getActiveCategories()
        );
    }


    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse>
    getCategoryById(

            @PathVariable Long id

    ) {

        return success(
                categoryService.getCategoryById(id)
        );
    }



    @GetMapping("/ml/{mlCategoryId}")
    public ResponseEntity<CategoryResponse>
    getCategoryByMlId(

            @PathVariable Integer mlCategoryId

    ) {

        return success(
                categoryService.getCategoryByMlId(
                        mlCategoryId
                )
        );
    }


    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<CategoryResponse>>
    getCategoriesByDepartment(

            @PathVariable Long departmentId

    ) {

        return success(
                categoryService.getCategoriesByDepartment(
                        departmentId
                )
        );
    }


    @GetMapping("/department/{departmentId}/active")
    public ResponseEntity<List<CategoryResponse>>
    getActiveCategoriesByDepartment(

            @PathVariable Long departmentId

    ) {

        return success(
                categoryService.getActiveCategoriesByDepartment(
                        departmentId
                )
        );
    }


    @PostMapping
    public ResponseEntity<CategoryResponse>
    createCategory(

            @Valid @RequestBody
            CreateCategoryRequest request

    ) {

        CategoryResponse response =
                categoryService.createCategory(request);

        return ResponseEntity

                .status(HttpStatus.CREATED)

                .cacheControl(CacheControl.noStore())

                .body(response);
    }


    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse>
    updateCategory(

            @PathVariable Long id,

            @Valid @RequestBody
            UpdateCategoryRequest request

    ) {

        return success(
                categoryService.updateCategory(
                        id,
                        request
                )
        );
    }


    @PatchMapping("/{id}/activate")
    public ResponseEntity<CategoryResponse>
    activateCategory(

            @PathVariable Long id

    ) {

        return success(
                categoryService.activateCategory(id)
        );
    }


    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<CategoryResponse>
    deactivateCategory(

            @PathVariable Long id

    ) {

        return success(
                categoryService.deactivateCategory(id)
        );
    }


    private <T> ResponseEntity<T> success(T data) {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(data);
    }
}