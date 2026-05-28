package com.TripsManagement.TripsManagement.modules.user;

import com.TripsManagement.TripsManagement.modules.role.RoleEntity;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.util.Set;

public record CreateUserRequest(
        @NotBlank(message = "Username is required") String username,
        @Email(message = "Valid email is required") String email,
        @NotBlank(message = "Password is required") String password,
        @NotBlank(message = "Full name is required") String fullName,
       @NotBlank(message = "Phone number is required") String phoneNumber,
        @NotEmpty(message = "At least one role is required") Set<RoleEntity> roleNames
) {}
