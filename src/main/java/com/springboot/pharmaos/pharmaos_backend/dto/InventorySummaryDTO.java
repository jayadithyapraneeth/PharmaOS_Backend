package com.springboot.pharmaos.pharmaos_backend.dto;

import com.springboot.pharmaos.pharmaos_backend.entity.UserRole;

import java.math.BigDecimal;

public record InventorySummaryDTO(//this is for a seller's inventory alerts and inventory management
    String productId,
    String productName,
    UserRole supplierRole,
    BigDecimal unitPrice,
    Integer minOrderQuantity,
    Long physicalQuantity,
    Long reservedQuantity,
    Long availableQuantity,
    Boolean isAvailable
){}
