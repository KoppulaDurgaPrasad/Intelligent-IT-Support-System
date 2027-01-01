package com.itsupport.backend.repository;




import com.itsupport.backend.entity.Category;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository
        extends JpaRepository<Category, Long> {

    Optional<Category> findByMlCategoryId(
            Integer mlCategoryId
    );

    Optional<Category> findByMlCategoryIdAndActiveTrue(
            Integer mlCategoryId
    );

    Optional<Category> findByNameIgnoreCase(String name);

    boolean existsByMlCategoryId(Integer mlCategoryId);

    boolean existsByNameIgnoreCase(String name);

    List<Category> findByActiveTrue();

    List<Category> findByDepartment_Id(Long departmentId);

    List<Category> findByDepartment_IdAndActiveTrue(
            Long departmentId
    );

    long countByActiveTrue();
}
