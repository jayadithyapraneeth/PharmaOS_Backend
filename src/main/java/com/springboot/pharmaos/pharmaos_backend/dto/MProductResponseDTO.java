package com.springboot.pharmaos.pharmaos_backend.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record MProductResponseDTO(
        String manufacturerId,
        String productId,
        String productName,
        String casNumber,
        String drugStrength,
        String dosageForm,
        String chemicalGrade,
        BigDecimal purityPercentage,
        BigDecimal unitPrice,
        Integer minOrderQuantity,
        Integer availableQuantity,
        Boolean availabilityStatus,
        Integer leadTimeDays,
        List<String> regulatoryCertificates,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
