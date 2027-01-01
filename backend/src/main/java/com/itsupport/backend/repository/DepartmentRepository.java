package com.itsupport.backend.repository;



import com.itsupport.backend.entity.Department;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DepartmentRepository
        extends JpaRepository<Department, Long> {


    Optional<Department> findByNameIgnoreCase(String name);

    Optional<Department> findByDepartmentCode(
            String departmentCode
    );

    boolean existsByNameIgnoreCase(String name);

    boolean existsByDepartmentCode(String departmentCode);

    List<Department> findByActiveTrue();

    List<Department> findBySupportDepartmentTrueAndActiveTrue();

    List<Department> findBySupportDepartmentFalseAndActiveTrue();

    long countByActiveTrue();

    long countBySupportDepartmentTrueAndActiveTrue();
}
