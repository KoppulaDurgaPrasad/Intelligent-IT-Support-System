
package com.itsupport.backend.config;

import com.itsupport.backend.entity.Category;
import com.itsupport.backend.entity.Department;
import com.itsupport.backend.entity.User;


import com.itsupport.backend.entity.enums.Role;
import com.itsupport.backend.repository.CategoryRepository;
import com.itsupport.backend.repository.DepartmentRepository;
import com.itsupport.backend.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final DepartmentRepository departmentRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.enabled:false}")
    private boolean adminEnabled;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(String... args) {

        log.info("Starting database initialization...");

        seedEmployeeDepartments();

        seedSupportDepartments();

        seedCategories();

        seedAdmin();

        log.info("Database initialization completed.");
    }


    private void seedEmployeeDepartments() {

        createDepartment(
                "Human Resources",
                "HR",
                "Employee management and human resources",
                false
        );

        createDepartment(
                "Finance",
                "FIN",
                "Financial management and accounting",
                false
        );

        createDepartment(
                "Marketing",
                "MKT",
                "Marketing and brand management",
                false
        );

        createDepartment(
                "Sales",
                "SALES",
                "Sales and customer relationships",
                false
        );

        createDepartment(
                "Engineering",
                "ENG",
                "Software engineering and development",
                false
        );

        createDepartment(
                "Administration",
                "ADMIN",
                "Administrative operations",
                false
        );

        createDepartment(
                "Operations",
                "OPS",
                "Business operations and management",
                false
        );

        log.info("Employee departments initialized.");
    }

    private void seedSupportDepartments() {

        createDepartment(
                "Identity Management",
                "IAM",
                "Account and authentication support",
                true
        );

        createDepartment(
                "IT Helpdesk",
                "HELPDESK",
                "General employee IT support",
                true
        );

        createDepartment(
                "Application Support",
                "APP_SUPPORT",
                "Enterprise application maintenance",
                true
        );

        createDepartment(
                "Hardware Support",
                "HW_SUPPORT",
                "Hardware and equipment troubleshooting",
                true
        );

        createDepartment(
                "IT Infrastructure",
                "IT_INFRA",
                "Network and infrastructure management",
                true
        );

        createDepartment(
                "Physical Security",
                "PHY_SEC",
                "Physical access and security management",
                true
        );

        createDepartment(
                "IT Operations",
                "IT_OPS",
                "System monitoring and operational alerts",
                true
        );

        createDepartment(
                "Procurement",
                "PROC",
                "IT equipment and software procurement",
                true
        );

        createDepartment(
                "Security Operations",
                "SEC_OPS",
                "Cybersecurity and security incident handling",
                true
        );

        createDepartment(
                "Service Management",
                "SVC_MGMT",
                "IT service reporting and capacity management",
                true
        );

        log.info("IT support departments initialized.");
    }

    private void createDepartment(
            String name,
            String code,
            String description,
            boolean supportDepartment
    ) {

        if (departmentRepository.existsByDepartmentCode(code)) {
            return;
        }

        Department department = Department.builder()
                .name(name)
                .departmentCode(code)
                .description(description)
                .supportDepartment(supportDepartment)
                .active(true)
                .build();

        departmentRepository.save(department);

        log.info("Department created: {}", name);
    }



    private void seedCategories() {

        createCategory(
                1,
                "Account and Authentication",
                "Login, password and account access issues",
                "IAM"
        );

        createCategory(
                3,
                "End User Support",
                "General employee IT assistance",
                "HELPDESK"
        );

        createCategory(
                4,
                "Enterprise Application Support",
                "Enterprise software and application issues",
                "APP_SUPPORT"
        );

        createCategory(
                5,
                "Hardware and Equipment Support",
                "Laptop, desktop, printer and hardware issues",
                "HW_SUPPORT"
        );

        createCategory(
                6,
                "Network and Infrastructure",
                "Network connectivity and infrastructure issues",
                "IT_INFRA"
        );

        createCategory(
                7,
                "Physical Access Management",
                "Building access and physical security issues",
                "PHY_SEC"
        );

        createCategory(
                8,
                "System Monitoring and Alerts",
                "System monitoring and operational alerts",
                "IT_OPS"
        );

        createCategory(
                9,
                "IT Procurement",
                "Hardware and software purchase requests",
                "PROC"
        );

        createCategory(
                11,
                "Security and Access Incidents",
                "Security incidents and unauthorized access",
                "SEC_OPS"
        );

        createCategory(
                12,
                "Capacity and Service Reporting",
                "Capacity planning and IT service reports",
                "SVC_MGMT"
        );

        log.info("ML ticket categories initialized.");
    }


    private void createCategory(
            Integer mlCategoryId,
            String name,
            String description,
            String departmentCode
    ) {

        if (categoryRepository.existsByMlCategoryId(mlCategoryId)) {
            return;
        }

        Department department = departmentRepository
                .findByDepartmentCode(departmentCode)
                .orElseThrow(() -> new IllegalStateException(
                        "Department not found: " + departmentCode
                ));

        Category category = Category.builder()
                .mlCategoryId(mlCategoryId)
                .name(name)
                .description(description)
                .department(department)
                .active(true)
                .build();

        categoryRepository.save(category);

        log.info("Category created: {}", name);
    }

    private void seedAdmin() {

        if (!adminEnabled) {

            log.info("Admin initialization disabled.");

            return;
        }

        if (adminEmail.isBlank() || adminPassword.isBlank()) {

            throw new IllegalStateException(
                    "Admin email and password must be configured."
            );
        }

        if (userRepository.existsByEmailIgnoreCase(adminEmail)) {

            log.info("Admin email already exists. Skipping creation.");

            return;
        }

        if (adminPassword.length() < 12 ||
                adminPassword.getBytes(
                        java.nio.charset.StandardCharsets.UTF_8
                ).length > 72) {

            throw new IllegalStateException(
                    "Admin password must contain at least 12 characters "
                            + "and no more than 72 UTF-8 bytes."
            );
        }

        if (userRepository.existsByEmployeeId("ADMIN-001")) {

            throw new IllegalStateException(
                    "Default admin employee ID already exists."
            );
        }

        Department department = departmentRepository
                .findByDepartmentCode("IT_OPS")
                .orElseThrow(() -> new IllegalStateException(
                        "IT Operations department not found."
                ));

        User admin = User.builder()
                .employeeId("ADMIN-001")
                .firstName("System")
                .lastName("Administrator")
                .email(adminEmail.trim().toLowerCase(
                        java.util.Locale.ROOT
                ))
                .password(passwordEncoder.encode(adminPassword))
                .department(department)
                .designation("IT System Administrator")
                .role(Role.ADMIN)
                .active(true)
                .build();

        userRepository.save(admin);

        log.info("Default administrator account created.");
    }
}
