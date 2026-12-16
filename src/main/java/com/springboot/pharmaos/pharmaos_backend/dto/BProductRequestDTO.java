package com.springboot.pharmaos.pharmaos_backend.dto;

import java.math.BigDecimal;

public record BProductRequestDTO(
        String productId,
        String productName,
        String brandName,
        String saltComposition,
        Short drugStrength,
        String dosageForm,
        String therapeuticCategory,
        String manufacturerId,
        String productLogoUrl,
        BigDecimal unitPrice,
        Integer minOrderQuantity,
        String schemeDetails,
        Boolean isAvailable
) {}

