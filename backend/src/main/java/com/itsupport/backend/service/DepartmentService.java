
package com.itsupport.backend.service;

import com.itsupport.backend.dto.request.CreateDepartmentRequest;
import com.itsupport.backend.dto.request.UpdateDepartmentRequest;
import com.itsupport.backend.dto.response.DepartmentResponse;

import com.itsupport.backend.entity.Department;

import com.itsupport.backend.exception.BadRequestException;
import com.itsupport.backend.exception.DuplicateResourceException;
import com.itsupport.backend.exception.ResourceNotFoundException;

import com.itsupport.backend.mapper.DepartmentMapper;

import com.itsupport.backend.repository.DepartmentRepository;
import com.itsupport.backend.repository.CategoryRepository;
import com.itsupport.backend.repository.UserRepository;
import com.itsupport.backend.repository.TicketRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final TicketRepository ticketRepository;
    private final DepartmentMapper departmentMapper;


    public List<DepartmentResponse> getAllDepartments() {

        return departmentRepository.findAll()
                .stream()
                .map(departmentMapper::toResponse)
                .toList();
    }

    public List<DepartmentResponse> getActiveDepartments() {

        return departmentRepository.findByActiveTrue()
                .stream()
                .map(departmentMapper::toResponse)
                .toList();
    }


    public List<DepartmentResponse> getEmployeeDepartments() {

        return departmentRepository
                .findBySupportDepartmentFalseAndActiveTrue()
                .stream()
                .map(departmentMapper::toResponse)
                .toList();
    }

    public List<DepartmentResponse> getSupportDepartments() {

        return departmentRepository
                .findBySupportDepartmentTrueAndActiveTrue()
                .stream()
                .map(departmentMapper::toResponse)
                .toList();
    }

    public DepartmentResponse getDepartmentById(Long id) {

        return departmentMapper.toResponse(
                getDepartmentEntity(id)
        );
    }

    public Department getDepartmentEntity(Long id) {

        return departmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Department", "id", id
                        )
                );
    }

    public Department getActiveDepartmentEntity(Long id) {

        Department department = getDepartmentEntity(id);

        if (!department.isActive()) {

            throw new BadRequestException(
                    "Department is inactive"
            );
        }

        return department;
    }

    public Department getActiveSupportDepartmentEntity(
            Long id
    ) {

        Department department =
                getActiveDepartmentEntity(id);

        if (!department.isSupportDepartment()) {

            throw new BadRequestException(
                    "Selected department is not a support department"
            );
        }

        return department;
    }


    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public DepartmentResponse createDepartment(
            CreateDepartmentRequest request
    ) {

        String name = request.getName().trim();

        String code = request.getDepartmentCode()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (departmentRepository
                .existsByNameIgnoreCase(name)) {

            throw new DuplicateResourceException(
                    "Department name already exists"
            );
        }

        if (departmentRepository
                .existsByDepartmentCode(code)) {

            throw new DuplicateResourceException(
                    "Department code already exists"
            );
        }

        Department department = Department.builder()
                .name(name)
                .departmentCode(code)
                .description(request.getDescription())
                .email(request.getEmail())
                .contactNumber(request.getContactNumber())
                .location(request.getLocation())
                .supportDepartment(
                        Boolean.TRUE.equals(
                                request.getSupportDepartment()
                        )
                )
                .active(true)
                .build();

        Department savedDepartment =
                departmentRepository.save(department);

        log.info(
                "Department created. ID: {}",
                savedDepartment.getId()
        );

        return departmentMapper.toResponse(
                savedDepartment
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public DepartmentResponse updateDepartment(
            Long id,
            UpdateDepartmentRequest request
    ) {

        Department department = getDepartmentEntity(id);

        String name = request.getName().trim();

        departmentRepository.findByNameIgnoreCase(name)
                .filter(existing ->
                        !existing.getId().equals(id)
                )
                .ifPresent(existing -> {

                    throw new DuplicateResourceException(
                            "Department name already exists"
                    );
                });

        department.setName(name);
        department.setDescription(request.getDescription());
        department.setEmail(request.getEmail());
        department.setContactNumber(request.getContactNumber());
        department.setLocation(request.getLocation());

        Department updatedDepartment =
                departmentRepository.save(department);

        log.info("Department updated. ID: {}", id);

        return departmentMapper.toResponse(
                updatedDepartment
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public DepartmentResponse activateDepartment(Long id) {

        Department department = getDepartmentEntity(id);

        department.setActive(true);

        log.info("Department activated. ID: {}", id);

        return departmentMapper.toResponse(
                departmentRepository.save(department)
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public DepartmentResponse deactivateDepartment(Long id) {

        Department department = getDepartmentEntity(id);

        if (!department.isActive()) {

            return departmentMapper.toResponse(department);
        }

        if (!categoryRepository
                .findByDepartment_IdAndActiveTrue(id)
                .isEmpty()) {

            throw new BadRequestException(
                    "Department contains active ticket categories"
            );
        }

        boolean hasActiveUsers = userRepository
                .findByDepartment_Id(id)
                .stream()
                .anyMatch(user -> user.isActive());

        if (hasActiveUsers) {

            throw new BadRequestException(
                    "Department contains active user accounts"
            );
        }

        if (ticketRepository
                .countByDepartment_IdAndArchivedFalse(id) > 0) {

            throw new BadRequestException(
                    "Department contains non-archived tickets"
            );
        }

        department.setActive(false);

        log.info("Department deactivated. ID: {}", id);

        return departmentMapper.toResponse(
                departmentRepository.save(department)
        );
    }
}
