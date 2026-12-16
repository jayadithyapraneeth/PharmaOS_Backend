package com.springboot.pharmaos.pharmaos_backend.dto;

//this is used for token exchange and refresh
public record TokenResponseDTO(
        String accessToken,
        String refreshToken,
        String tokenType,
        Long expiresIn
) {}
