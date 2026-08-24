package com.idrop.dto;

import com.idrop.entity.Role;
import jakarta.validation.constraints.*;

public record RegisterRequest(@NotBlank String name, @Email @NotBlank String email, @NotBlank String password, @NotBlank String phone, @NotNull Role role) { }
