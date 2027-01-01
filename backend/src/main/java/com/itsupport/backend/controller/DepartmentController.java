package com.itsupport.backend.controller;

import com.itsupport.backend.dto.request.CreateDepartmentRequest;
import com.itsupport.backend.dto.request.UpdateDepartmentRequest;

import com.itsupport.backend.dto.response.DepartmentResponse;

import com.itsupport.backend.service.DepartmentService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;


    @GetMapping
    public ResponseEntity<List<DepartmentResponse>>
    getAllDepartments() {

        return success(
                departmentService.getAllDepartments()
        );
    }


    @GetMapping("/active")
    public ResponseEntity<List<DepartmentResponse>>
    getActiveDepartments() {

        return success(
                departmentService.getActiveDepartments()
        );
    }


    @GetMapping("/employee")
    public ResponseEntity<List<DepartmentResponse>>
    getEmployeeDepartments() {

        return success(
                departmentService.getEmployeeDepartments()
        );
    }


    @GetMapping("/support")
    public ResponseEntity<List<DepartmentResponse>>
    getSupportDepartments() {

        return success(
                departmentService.getSupportDepartments()
        );
    }


    @GetMapping("/{id}")
    public ResponseEntity<DepartmentResponse>
    getDepartmentById(

            @PathVariable Long id

    ) {

        return success(
                departmentService.getDepartmentById(id)
        );
    }

    @PostMapping
    public ResponseEntity<DepartmentResponse>
    createDepartment(

            @Valid @RequestBody
            CreateDepartmentRequest request

    ) {

        DepartmentResponse response =
                departmentService.createDepartment(
                        request
                );

        return ResponseEntity

                .status(HttpStatus.CREATED)

                .cacheControl(CacheControl.noStore())

                .body(response);
    }


    @PutMapping("/{id}")
    public ResponseEntity<DepartmentResponse>
    updateDepartment(

            @PathVariable Long id,

            @Valid @RequestBody
            UpdateDepartmentRequest request

    ) {

        return success(
                departmentService.updateDepartment(
                        id,
                        request
                )
        );
    }


    @PatchMapping("/{id}/activate")
    public ResponseEntity<DepartmentResponse>
    activateDepartment(

            @PathVariable Long id

    ) {

        return success(
                departmentService.activateDepartment(id)
        );
    }


    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<DepartmentResponse>
    deactivateDepartment(

            @PathVariable Long id

    ) {

        return success(
                departmentService.deactivateDepartment(id)
        );
    }


    private <T> ResponseEntity<T> success(T data) {

        return ResponseEntity.ok()

                .cacheControl(CacheControl.noStore())

                .body(data);
    }
}