package com.springboot.pharmaos.pharmaos_backend.dto;

public record PasswordResetRequestDTO(
        String email,
        String oldPassword,
        String newPassword
) {}