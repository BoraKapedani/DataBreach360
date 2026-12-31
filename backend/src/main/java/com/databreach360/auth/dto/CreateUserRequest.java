package com.databreach360.auth.dto;

import jakarta.validation.constraints.*;
import java.util.Set;

public record CreateUserRequest(
    @NotBlank @Size(max = 120) String fullName,
    @NotBlank @Email @Size(max = 254) String email,
    @NotBlank @Size(min = 14, max = 128) String password,
    @NotEmpty @Size(max = 5) Set<@NotBlank String> roleCodes,
    Long clientId
) {}
