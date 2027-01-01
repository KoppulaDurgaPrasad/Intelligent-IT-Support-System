package com.itsupport.backend.repository;



import com.itsupport.backend.entity.User;
import com.itsupport.backend.entity.enums.Role;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmailIgnoreCase(String email);

    Optional<User> findByEmployeeId(String employeeId);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmployeeId(String employeeId);

    List<User> findByRole(Role role);

    List<User> findByRoleAndActiveTrue(Role role);

    List<User> findByActiveTrue();

    List<User> findByActiveFalse();

    List<User> findByDepartment_Id(Long departmentId);

    List<User> findByDepartment_IdAndRole(
            Long departmentId,
            Role role
    );

    long countByRole(Role role);

    long countByActiveTrue();

    long countByActiveFalse();

    Page<User> findByRole(Role role, Pageable pageable);

    Page<User> findByRoleAndActive(
            Role role,
            boolean active,
            Pageable pageable
    );

    @Query(value = """
        SELECT *
        FROM users
        WHERE id = :id
        FOR UPDATE
        """, nativeQuery = true)
    Optional<User> findByIdForUpdate(@Param("id") Long id);

    @Query(value = """
        SELECT *
        FROM users
        WHERE UPPER(email) = UPPER(:email)
        FOR UPDATE
        """, nativeQuery = true)
    Optional<User> findOneByEmailIgnoreCase(
            @Param("email") String email
    );

    long countByRoleAndActive(
            Role role,
            boolean active
    );

    Optional<User> findByGoogleSubject(String googleSubject);
}
