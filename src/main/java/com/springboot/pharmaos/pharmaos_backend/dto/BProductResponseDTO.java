package com.springboot.pharmaos.pharmaos_backend.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record BProductResponseDTO(
        String brandId,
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
        Integer availableQuantity,
        Boolean isAvailable,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}

