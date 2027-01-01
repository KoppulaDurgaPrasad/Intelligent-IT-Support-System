package com.itsupport.backend.entity;




import com.fasterxml.jackson.annotation.JsonIgnore;
import com.itsupport.backend.entity.enums.Gender;
import com.itsupport.backend.entity.enums.Role;
import org.springframework.security.access.prepost.PreAuthorize;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String employeeId;

    @Column(nullable = false, length = 50)
    private String firstName;

    @Column(nullable = false, length = 50)
    private String lastName;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @JsonIgnore
    @Column(nullable = false, length = 255)
    private String password;

    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(length = 25)
    private Gender gender;

    @Column(length = 20)
    private String contactNumber;

    @Column(length = 20)
    private String alternateContactNumber;

    @Column(length = 500)
    private String address;

    @Column(length = 100)
    private String city;

    @Column(length = 100)
    private String state;

    @Column(length = 100)
    private String country;

    @Column(length = 15)
    private String postalCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @Column(length = 100)
    private String designation;

    @Column(length = 100)
    private String officeLocation;

    private LocalDate joiningDate;

    @Column(length = 500)
    private String profileImageUrl;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.USER;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;

    private LocalDateTime lastLogin;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @JsonIgnore
    @Column(name = "token_version")
    private Long tokenVersion;

    @JsonIgnore
    @Column(name = "google_subject", unique = true, length = 255)
    private String googleSubject;

    @Transient
    public Integer getAge() {

        if (dateOfBirth == null) {
            return null;
        }

        return Period.between(
                dateOfBirth,
                LocalDate.now()
        ).getYears();
    }

    @Transient
    public String getFullName() {
        return firstName + " " + lastName;
    }

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    @Transient
    @JsonIgnore
    public long getEffectiveTokenVersion() {
        return tokenVersion == null ? 0L : tokenVersion;
    }
}
