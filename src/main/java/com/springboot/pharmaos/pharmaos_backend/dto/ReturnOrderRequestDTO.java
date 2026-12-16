package com.springboot.pharmaos.pharmaos_backend.dto;

import com.springboot.pharmaos.pharmaos_backend.entity.OrderItemStructure;

import java.util.List;

public record ReturnOrderRequestDTO(
        String orderId,
        String buyerId,
        String sellerId,
        List<OrderItemStructure> returnedItems,
        String reason
) {}
