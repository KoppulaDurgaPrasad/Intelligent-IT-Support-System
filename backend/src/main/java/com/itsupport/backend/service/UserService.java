package com.itsupport.backend.service;

import com.itsupport.backend.dto.request.ChangePasswordRequest;
import com.itsupport.backend.dto.request.UpdateProfileRequest;
import com.itsupport.backend.dto.response.AdminOptionResponse;
import com.itsupport.backend.dto.response.PageResponse;
import com.itsupport.backend.dto.response.UserResponse;

import com.itsupport.backend.entity.User;
import com.itsupport.backend.entity.enums.Role;

import com.itsupport.backend.repository.UserRepository;
import com.itsupport.backend.mapper.UserMapper;

import com.itsupport.backend.exception.BadRequestException;
import com.itsupport.backend.exception.ForbiddenException;
import com.itsupport.backend.exception.ResourceNotFoundException;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Validated
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;


    @PreAuthorize(
            "hasAnyRole('USER', 'ADMIN') and " +
                    "#p0 != null and authentication.name == #p0.toString()"
    )
    public UserResponse getMyProfile(Long userId) {

        User user = getActiveUser(userId);

        return userMapper.toResponse(user);
    }


    @PreAuthorize(
            "hasAnyRole('USER', 'ADMIN') and " +
                    "#p0 != null and authentication.name == #p0.toString()"
    )
    @Transactional
    public UserResponse updateProfile(
            Long userId,
            @Valid UpdateProfileRequest request
    ) {

        User user = getUserForUpdate(userId);

        checkActive(user);

        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());

        user.setDateOfBirth(request.getDateOfBirth());
        user.setGender(request.getGender());

        user.setContactNumber(request.getContactNumber());
        user.setAlternateContactNumber(
                request.getAlternateContactNumber()
        );

        user.setAddress(request.getAddress());
        user.setCity(request.getCity());
        user.setState(request.getState());
        user.setCountry(request.getCountry());
        user.setPostalCode(request.getPostalCode());

        User updatedUser = userRepository.saveAndFlush(user);

        log.info("Profile updated for user ID: {}", userId);

        return userMapper.toResponse(updatedUser);
    }


    @PreAuthorize(
            "hasAnyRole('USER', 'ADMIN') and " +
                    "#p0 != null and authentication.name == #p0.toString()"
    )
    @Transactional
    public void changePassword(
            Long userId,
            @Valid ChangePasswordRequest request
    ) {

        User user = getUserForUpdate(userId);

        checkActive(user);

        String currentPassword = request.getCurrentPassword();
        String newPassword = request.getNewPassword();

        validatePasswordSize(currentPassword);

        if (!passwordEncoder.matches(
                currentPassword,
                user.getPassword()
        )) {

            throw new BadRequestException(
                    "Current password is incorrect."
            );
        }

        if (!newPassword.equals(request.getConfirmPassword())) {

            throw new BadRequestException(
                    "New password and confirm password do not match."
            );
        }

        if (newPassword.length() < 12) {

            throw new BadRequestException(
                    "Password must contain at least 12 characters."
            );
        }

        validatePasswordSize(newPassword);

        if (passwordEncoder.matches(
                newPassword,
                user.getPassword()
        )) {

            throw new BadRequestException(
                    "New password must be different from current password."
            );
        }

        user.setPassword(passwordEncoder.encode(newPassword));

        incrementTokenVersion(user);

        userRepository.save(user);

        log.info("Password changed for user ID: {}", userId);
    }


    @PreAuthorize(
            "hasRole('ADMIN') and " +
                    "#p0 != null and authentication.name == #p0.toString()"
    )
    public PageResponse<UserResponse> getAllUsers(
            Long adminId,
            int page,
            int size,
            Boolean active
    ) {

        requireAdmin(adminId);

        if (page < 0 || size < 1 || size > 100) {

            throw new BadRequestException(
                    "Invalid pagination parameters."
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Direction.DESC,
                        "createdAt",
                        "id"
                )
        );

        Page<User> users;

        if (active == null) {

            users = userRepository.findByRole(
                    Role.USER,
                    pageable
            );

        } else {

            users = userRepository.findByRoleAndActive(
                    Role.USER,
                    active,
                    pageable
            );
        }

        Page<UserResponse> response =
                users.map(userMapper::toResponse);

        return PageResponse.from(response);
    }


    @PreAuthorize(
            "hasRole('ADMIN') and " +
                    "#p0 != null and authentication.name == #p0.toString()"
    )
    public UserResponse getUserById(
            Long adminId,
            Long userId
    ) {

        requireAdmin(adminId);

        User user = getUserEntity(userId);

        checkEmployeeAccount(user);

        return userMapper.toResponse(user);
    }


    @PreAuthorize(
            "hasRole('ADMIN') and " +
                    "#p0 != null and authentication.name == #p0.toString()"
    )
    @Transactional
    public UserResponse updateAccountStatus(
            Long adminId,
            Long userId,
            boolean active
    ) {

        requireAdmin(adminId);

        User user = getUserForUpdate(userId);

        checkEmployeeAccount(user);

        if (user.isActive() == active) {

            return userMapper.toResponse(user);
        }

        user.setActive(active);

        incrementTokenVersion(user);

        User updatedUser = userRepository.saveAndFlush(user);

        log.info(
                "Account status updated. Admin: {}, User: {}, Active: {}",
                adminId,
                userId,
                active
        );

        return userMapper.toResponse(updatedUser);
    }

    @PreAuthorize(
            "hasRole('ADMIN') and " +
                    "#p0 != null and authentication.name == #p0.toString()"
    )
    public List<AdminOptionResponse> getAssignableAdmins(
            Long adminId
    ) {

        requireAdmin(adminId);

        return userRepository
                .findByRoleAndActiveTrue(Role.ADMIN)

                .stream()

                .map(admin -> new AdminOptionResponse(

                        admin.getId(),

                        admin.getEmployeeId(),

                        admin.getFullName(),

                        admin.getDepartment() == null
                                ? null
                                : admin.getDepartment().getId(),

                        admin.getDepartment() == null
                                ? null
                                : admin.getDepartment().getName()

                ))

                .toList();
    }


    public User getUserEntity(Long userId) {

        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with ID: " + userId
                ));
    }


    public User getActiveUser(Long userId) {

        User user = getUserEntity(userId);

        checkActive(user);

        return user;
    }


    public User requireAdmin(Long adminId) {

        User admin = getActiveUser(adminId);

        if (admin.getRole() != Role.ADMIN) {

            throw new ForbiddenException(
                    "Administrator access required."
            );
        }

        return admin;
    }


    private User getUserForUpdate(Long userId) {

        return userRepository.findByIdForUpdate(userId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "User not found with ID: " + userId
                ));
    }

    private void checkActive(User user) {

        if (!user.isActive()) {

            throw new ForbiddenException(
                    "This account has been deactivated."
            );
        }
    }

    private void checkEmployeeAccount(User user) {

        if (user.getRole() != Role.USER) {

            throw new ForbiddenException(
                    "This operation is permitted only on employee accounts."
            );
        }
    }

    private void incrementTokenVersion(User user) {

        user.setTokenVersion(
                user.getEffectiveTokenVersion() + 1
        );
    }

    private void validatePasswordSize(String password) {

        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new BadRequestException(
                    "Password must not exceed 72 UTF-8 bytes."
            );
        }
    }
}