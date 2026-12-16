package com.springboot.pharmaos.pharmaos_backend.dto;

public record LegalDocumentVerificationDTO(
        String userId,
        String drugLicenseNumber,
        String gstin,
        String documentUrl
) {}
