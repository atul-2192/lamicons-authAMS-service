package com.Lamicons.AuthAmsService.dto.request;

import com.Lamicons.AuthAmsService.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for creating instructor and coordinator accounts.
 * Can only be used by administrators to create staff accounts.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateStaffAccountRequestDTO {

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    @Size(max = 100, message = "Email should not exceed 100 characters")
    private String email;

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name should not exceed 100 characters")
    private String name;

    @Size(max = 50, message = "University ID should not exceed 50 characters")
    private String universityId;

    @NotNull(message = "Role is required")
    private Role role; // INSTRUCTOR or COORDINATOR

    @Size(max = 200, message = "Department should not exceed 200 characters")
    private String department;

    @Size(max = 15, message = "Phone should not exceed 15 characters")
    private String phone;
}