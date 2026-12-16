package com.springboot.pharmaos.pharmaos_backend.dto;

import com.springboot.pharmaos.pharmaos_backend.entity.UserRole;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record BatchResponseDTO(
        String supplierId,
        UserRole supplierRole,
        String productId,
        String batchNumber,
        LocalDate expiryDate,
        Integer recordedQuantity,
        String unregisteredManufacturerName,
        String manufacturerId,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {}
