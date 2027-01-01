package com.itsupport.backend.entity;




import com.itsupport.backend.entity.enums.Priority;
import com.itsupport.backend.entity.enums.TicketStatus;
import com.itsupport.backend.entity.enums.TicketType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "tickets",
        indexes = {
                @Index(name = "idx_ticket_status", columnList = "status"),
                @Index(name = "idx_ticket_user", columnList = "user_id"),
                @Index(name = "idx_ticket_priority", columnList = "priority"),
                @Index(name = "idx_ticket_department", columnList = "department_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String ticketNumber;

    @Column(nullable = false, length = 300)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_admin_id")
    private User assignedAdmin;

    private Integer predictedCategoryId;

    @Column(length = 150)
    private String predictedCategoryName;

    @Column(length = 100)
    private String predictedDepartment;

    private Integer predictedUrgencyId;

    @Column(length = 50)
    private String predictedUrgency;

    private Integer predictedImpactId;

    @Column(length = 50)
    private String predictedImpact;

    private Integer predictedPriorityId;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private Priority predictedPriority;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private TicketType predictedTicketType;

    private LocalDateTime predictedAt;

    private Integer urgencyId;

    @Column(length = 50)
    private String urgency;

    private Integer impactId;

    @Column(length = 50)
    private String impact;

    private Integer priorityId;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Priority priority = Priority.MANUAL_REVIEW;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TicketType ticketType = TicketType.UNKNOWN;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TicketStatus status = TicketStatus.PENDING;

    @Builder.Default
    @Column(nullable = false)
    private boolean mlProcessed = false;

    @Builder.Default
    @Column(nullable = false)
    private boolean requiresReview = true;

    @Builder.Default
    @Column(nullable = false)
    private boolean manuallyOverridden = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;

    private LocalDateTime reviewedAt;

    @Column(columnDefinition = "TEXT")
    private String reviewRemarks;

    @Column(columnDefinition = "TEXT")
    private String resolutionNotes;

    @Column(length = 500)
    private String attachmentUrl;

    private LocalDateTime assignedAt;

    private LocalDateTime resolvedAt;

    private LocalDateTime closedAt;

    @Builder.Default
    @Column(nullable = false)
    private boolean archived = false;

    private LocalDateTime archivedAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
