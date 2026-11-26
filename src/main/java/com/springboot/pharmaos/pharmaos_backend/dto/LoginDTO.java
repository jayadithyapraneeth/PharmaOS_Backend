package com.springboot.pharmaos.pharmaos_backend.dto;

public record LoginDTO(
        String userId,
        String passwordHash,
        String role
){}
