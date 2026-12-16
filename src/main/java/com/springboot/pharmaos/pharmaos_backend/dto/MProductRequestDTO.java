package com.springboot.pharmaos.pharmaos_backend.dto;

import java.math.BigDecimal;
import java.util.List;

public record MProductRequestDTO(
        String productId,
        String productName,
        String casNumber,
        String drugStrength,
        String dosageForm,
        String chemicalGrade,
        BigDecimal purityPercentage,
        BigDecimal unitPrice,
        Integer minOrderQuantity,
        Integer leadTimeDays,
        List<String> regulatoryCertificates,
        Boolean availabilityStatus
) {}
