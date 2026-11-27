package com.springboot.pharmaos.pharmaos_backend.dto;

public record LegalDocumentVerificationDTO(
        Integer userId,
        String drugLicenseNumber,
        String gstin,
        String documentUrl
) {}
