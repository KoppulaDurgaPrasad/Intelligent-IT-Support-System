package com.itsupport.backend.service;

import com.itsupport.backend.dto.request.RegisterRequest;
import com.itsupport.backend.dto.request.LoginRequest;
import com.itsupport.backend.dto.response.UserResponse;
import com.itsupport.backend.entity.User;
import com.itsupport.backend.entity.Department;
import com.itsupport.backend.entity.enums.Role;
import com.itsupport.backend.repository.UserRepository;
import com.itsupport.backend.mapper.UserMapper;
import com.itsupport.backend.exception.BadRequestException;
import com.itsupport.backend.exception.DuplicateResourceException;
import com.itsupport.backend.exception.UnauthorizedException;
import jakarta.annotation.PostConstruct;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Validated
public class AuthService {

    private final UserRepository userRepository;
    private final DepartmentService departmentService;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    private String dummyPasswordHash;

    @PostConstruct
    public void initialize() {

        dummyPasswordHash = passwordEncoder.encode(
                UUID.randomUUID().toString()
        );
    }

    @Transactional
    public UserResponse register(
            @Valid RegisterRequest request
    ) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        String employeeId = request.getEmployeeId()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!request.getPassword().equals(
                request.getConfirmPassword()
        )) {

            throw new BadRequestException(
                    "Password and confirm password do not match."
            );
        }

        validatePassword(request.getPassword());

        if (userRepository.existsByEmailIgnoreCase(email)) {

            throw new DuplicateResourceException(
                    "Email address is already registered."
            );
        }

        if (userRepository.existsByEmployeeId(employeeId)) {

            throw new DuplicateResourceException(
                    "Employee ID is already registered."
            );
        }

        Department department =
                departmentService.getActiveDepartmentEntity(
                        request.getDepartmentId()
                );

        if (department.isSupportDepartment()) {

            throw new BadRequestException(
                    "Please select an employee department."
            );
        }

        User user = User.builder()

                .employeeId(employeeId)

                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())

                .email(email)

                .password(
                        passwordEncoder.encode(
                                request.getPassword()
                        )
                )

                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())

                .contactNumber(request.getContactNumber())

                .alternateContactNumber(
                        request.getAlternateContactNumber()
                )

                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .country(request.getCountry())
                .postalCode(request.getPostalCode())

                .department(department)

                .designation(request.getDesignation())
                .officeLocation(request.getOfficeLocation())
                .joiningDate(request.getJoiningDate())

                .role(Role.USER)
                .active(true)
                .tokenVersion(0L)

                .build();

        User savedUser = userRepository.saveAndFlush(user);

        log.info(
                "Employee account registered. User ID: {}",
                savedUser.getId()
        );

        return userMapper.toResponse(savedUser);
    }

    @Transactional
    public AuthenticatedAccount authenticate(
            @Valid LoginRequest request
    ) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        String password = request.getPassword();

        if (password.getBytes(
                StandardCharsets.UTF_8
        ).length > 72) {

            throw new UnauthorizedException(
                    "Invalid email or password."
            );
        }

        User user = userRepository
                .findOneByEmailIgnoreCase(email)
                .orElse(null);

        String storedPassword = user == null
                ? dummyPasswordHash
                : user.getPassword();

        boolean validPassword = passwordEncoder.matches(
                password,
                storedPassword
        );

        if (user == null ||
                !validPassword ||
                !user.isActive()) {

            throw new UnauthorizedException(
                    "Invalid email or password."
            );
        }

        user.setLastLogin(LocalDateTime.now());

        userRepository.saveAndFlush(user);

        log.info(
                "Authentication successful. User ID: {}, Role: {}",
                user.getId(),
                user.getRole()
        );

        return new AuthenticatedAccount(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getEffectiveTokenVersion(),
                userMapper.toResponse(user)
        );
    }

    private void validatePassword(String password) {

        if (password.length() < 12) {

            throw new BadRequestException(
                    "Password must contain at least 12 characters."
            );
        }

        if (password.getBytes(
                StandardCharsets.UTF_8
        ).length > 72) {

            throw new BadRequestException(
                    "Password must not exceed 72 UTF-8 bytes."
            );
        }
    }

    public record AuthenticatedAccount(
            Long userId,
            String email,
            Role role,
            long tokenVersion,
            UserResponse profile
    ) {
    }
}