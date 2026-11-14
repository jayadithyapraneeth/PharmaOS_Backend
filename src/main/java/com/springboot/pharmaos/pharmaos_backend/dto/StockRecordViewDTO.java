package com.springboot.pharmaos.pharmaos_backend.dto;

public record StockRecordViewDTO(
        String productId,
        String productName,
        String productSource,
        Long aggregateQuantity
) {
}
