package com.springboot.pharmaos.pharmaos_backend.dto;

import com.springboot.pharmaos.pharmaos_backend.entity.OrderItemStructure;

import java.util.List;

public record ReturnOrderRequestDTO(
        Integer orderId,
        Integer buyerId,
        Integer sellerId,
        List<OrderItemStructure> returnedItems,
        String reason
) {}
