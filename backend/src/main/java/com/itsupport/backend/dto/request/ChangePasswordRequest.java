package com.itsupport.backend.dto.request;

import jakarta.validation.constraints.*;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangePasswordRequest {

    @NotBlank(message = "Current password is required")
    @Size(max = 72)
    private String currentPassword;

    @NotBlank(message = "New password is required")
    @Size(min = 12, max = 72)
    private String newPassword;

    @NotBlank(message = "Confirm password is required")
    @Size(min = 12, max = 72)
    private String confirmPassword;
}
