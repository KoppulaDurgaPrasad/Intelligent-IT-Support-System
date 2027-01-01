package com.itsupport.backend.repository;



import com.itsupport.backend.entity.Ticket;
import com.itsupport.backend.entity.enums.Priority;
import com.itsupport.backend.entity.enums.TicketStatus;
import com.itsupport.backend.entity.enums.TicketType;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository
        extends JpaRepository<Ticket, Long> {


    Optional<Ticket> findByTicketNumber(String ticketNumber);

    Optional<Ticket> findByIdAndArchivedFalse(Long id);

    boolean existsByTicketNumber(String ticketNumber);

    Page<Ticket> findByArchivedFalse(Pageable pageable);

    Page<Ticket> findByArchivedTrue(Pageable pageable);


    Page<Ticket> findByUser_IdAndArchivedFalse(
            Long userId,
            Pageable pageable
    );

    Optional<Ticket> findByIdAndUser_IdAndArchivedFalse(
            Long ticketId,
            Long userId
    );

    Page<Ticket> findByUser_IdAndStatusAndArchivedFalse(
            Long userId,
            TicketStatus status,
            Pageable pageable
    );


    Page<Ticket> findByStatusAndArchivedFalse(
            TicketStatus status,
            Pageable pageable
    );

    Page<Ticket> findByPriorityAndArchivedFalse(
            Priority priority,
            Pageable pageable
    );

    Page<Ticket> findByTicketTypeAndArchivedFalse(
            TicketType ticketType,
            Pageable pageable
    );


    Page<Ticket> findByDepartment_IdAndArchivedFalse(
            Long departmentId,
            Pageable pageable
    );

    Page<Ticket> findByCategory_IdAndArchivedFalse(
            Long categoryId,
            Pageable pageable
    );

    Page<Ticket> findByAssignedAdmin_IdAndArchivedFalse(
            Long adminId,
            Pageable pageable
    );

    Page<Ticket> findByAssignedAdminIsNullAndArchivedFalse(
            Pageable pageable
    );


    Page<Ticket> findByRequiresReviewTrueAndArchivedFalse(
            Pageable pageable
    );

    Page<Ticket> findByMlProcessedFalseAndArchivedFalse(
            Pageable pageable
    );

    Page<Ticket> findByManuallyOverriddenTrueAndArchivedFalse(
            Pageable pageable
    );


    Page<Ticket> findByCreatedAtBetweenAndArchivedFalse(
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable
    );


    @Query("""
        SELECT t FROM Ticket t
        WHERE t.archived = false
        AND (
            LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(t.ticketNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
        )
        """)
    Page<Ticket> searchTickets(
            @Param("keyword") String keyword,
            Pageable pageable
    );


    @Query("""
        SELECT t FROM Ticket t
        WHERE t.archived = false
        AND t.user.id = :userId
        AND (
            LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(t.ticketNumber) LIKE LOWER(CONCAT('%', :keyword, '%'))
        )
        """)
    Page<Ticket> searchUserTickets(
            @Param("userId") Long userId,
            @Param("keyword") String keyword,
            Pageable pageable
    );


    long countByArchivedFalse();

    long countByArchivedTrue();

    long countByStatusAndArchivedFalse(
            TicketStatus status
    );

    long countByPriorityAndArchivedFalse(
            Priority priority
    );

    long countByTicketTypeAndArchivedFalse(
            TicketType ticketType
    );

    long countByDepartment_IdAndArchivedFalse(
            Long departmentId
    );

    long countByRequiresReviewTrueAndArchivedFalse();

    long countByMlProcessedTrueAndArchivedFalse();

    long countByManuallyOverriddenTrueAndArchivedFalse();

    long countByUser_IdAndArchivedFalse(Long userId);

    long countByUser_IdAndStatusAndArchivedFalse(
            Long userId,
            TicketStatus status
    );

    long countByUser_IdAndPriorityAndArchivedFalse(
            Long userId,
            Priority priority
    );


    @Query("""
        SELECT t.status, COUNT(t)
        FROM Ticket t
        WHERE t.archived = false
        GROUP BY t.status
        """)
    List<Object[]> countTicketsByStatus();

    @Query("""
        SELECT t.priority, COUNT(t)
        FROM Ticket t
        WHERE t.archived = false
        GROUP BY t.priority
        """)
    List<Object[]> countTicketsByPriority();

    @Query("""
        SELECT d.name, COUNT(t)
        FROM Ticket t
        LEFT JOIN t.department d
        WHERE t.archived = false
        GROUP BY d.name
        """)
    List<Object[]> countTicketsByDepartment();

    @Query("""
        SELECT c.name, COUNT(t)
        FROM Ticket t
        LEFT JOIN t.category c
        WHERE t.archived = false
        GROUP BY c.name
        """)
    List<Object[]> countTicketsByCategory();

    @Query(value = """
        SELECT *
        FROM tickets
        WHERE id = :id
        FOR UPDATE
        """, nativeQuery = true)
    Optional<Ticket> findByIdForUpdate(@Param("id") Long id);


    long countByUser_IdAndRequiresReviewTrueAndArchivedFalse(
            Long userId
    );

    long countByMlProcessedTrueAndManuallyOverriddenTrueAndArchivedFalse();


    @Query("""
        SELECT t.ticketType, COUNT(t)
        FROM Ticket t
        WHERE t.archived = false
        GROUP BY t.ticketType
        """)
    List<Object[]> countTicketsByType();


    @Query("""
        SELECT t.status, t.priority, COUNT(t)
        FROM Ticket t
        WHERE t.archived = false
        AND t.user.id = :userId
        GROUP BY t.status, t.priority
        """)
    List<Object[]> getUserDashboardStatistics(
            @Param("userId") Long userId
    );



    @Query(value = """
        SELECT DATE_FORMAT(created_at, '%Y-%m-%d'),
               COUNT(*)
        FROM tickets
        WHERE archived = false
        AND created_at >= :startDate
        AND created_at < :endDate
        GROUP BY DATE_FORMAT(created_at, '%Y-%m-%d')
        ORDER BY DATE_FORMAT(created_at, '%Y-%m-%d')
        """, nativeQuery = true)
    List<Object[]> countTicketsByDate(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );


    @Query(value = """
        SELECT AVG(
            TIMESTAMPDIFF(
                SECOND,
                created_at,
                resolved_at
            )
        ) / 3600.0
        FROM tickets
        WHERE archived = false
        AND status IN ('RESOLVED', 'CLOSED')
        AND resolved_at IS NOT NULL
        AND resolved_at >= created_at
        """, nativeQuery = true)
    Number getAverageResolutionTimeHours();
}
