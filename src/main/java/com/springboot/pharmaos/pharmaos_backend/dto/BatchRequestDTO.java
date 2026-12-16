package com.springboot.pharmaos.pharmaos_backend.dto;

import java.time.LocalDate;

public record BatchRequestDTO(
        String productId,
        String batchNumber,
        LocalDate expiryDate,
        Integer recordedQuantity,
        String unregisteredManufacturerName,
        String manufacturerId
) {
    public BatchRequestDTO {
        if (unregisteredManufacturerName == null || unregisteredManufacturerName.isBlank()) {
            unregisteredManufacturerName = "Primary_Source";
        }
    }
}
